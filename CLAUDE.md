# CLAUDE.md

Bu dosya, bu depoda çalışan Claude Code (ve diğer geliştiriciler) için rehberdir. Kod
yazmadan önce buradaki mimari kararlara, klasör yapısına ve stil kurallarına uyulmalıdır.

## Proje Özeti

Bu proje bir **League of Legends Discord botudur**. Botun temel amacı, kullanıcıların
slash komutlarıyla şampiyonlar hakkında öneri (rün, çekirdek eşya, ipucu) almasını
sağlamaktır. Örnek: `/champion vayne` komutu, Vayne için önerilen rünleri, çekirdek
eşyaları ve ipucunu zengin bir embed olarak döner. Komut, kullanıcı yazarken şampiyon
adına göre **autocomplete** önerileri sunar.

### Teknoloji Yığını

- **Dil:** Java 17+
- **Framework:** Spring Boot 3.x
- **Discord kütüphanesi:** JDA (Java Discord API) 5.x
- **Build aracı:** Maven (veya Gradle — proje başında birine karar verilip tutarlı kalınmalı)
- **Veri kaynağı:** Statik JSON dosyaları (`src/main/resources/data/` altında)

### Kesin Kurallar (Non-negotiable)

1. **KESİNLİKLE web scraping YAPILMAZ.** Şampiyon verileri yalnızca depoya dahil edilen
   statik JSON dosyalarından okunur. op.gg, u.gg, mobalytics gibi sitelere HTTP isteği
   atan, HTML parse eden veya headless tarayıcı kullanan hiçbir kod yazılmaz.
2. Dış API çağrısı (ör. Riot API) yalnızca ileride açıkça istenirse ve ayrı bir katmanda
   eklenir; şampiyon verisi için kullanılmaz.
3. Discord bot token'ı ve gizli anahtarlar **asla** koda veya JSON'a gömülmez;
   ortam değişkeni / `application.yml` dışı konfigürasyonla sağlanır.

## Mimari

Bot, katmanlı (layered) bir mimari kullanır. JDA olay dünyası ile Spring dünyası
arasındaki köprü, Spring bean'i olarak yönetilen listener ve komut handler'larıdır.

```
Discord (kullanıcı)
    │  slash command: /champion vayne        │  autocomplete: kullanıcı "va" yazıyor
    ▼                                         ▼
JDA Gateway ──► SlashCommandListener (JDA EventListener, Spring @Component)
                    │  onSlashCommandInteraction        onCommandAutoCompleteInteraction
                    │  komut adına göre yönlendirir      → command.autocomplete(...)
                    ▼
                SlashCommand handler (ör. ChampionCommand)
                    │  iş mantığını servise devreder
                    ▼
                ChampionService  ──►  ChampionRepository (JSON'dan okur)
                    │                     │
                    │                     ▼
                    │                 src/main/resources/data/champions.json
                    ▼
                EmbedBuilder ile zengin yanıt (thumbnail + field'lar) ──► kullanıcıya reply
```

### Katmanların Sorumlulukları

- **config/** — Spring ve JDA konfigürasyonu. JDA örneğini bir `@Bean` olarak kurar,
  intent'leri ayarlar, listener'ları kaydeder ve slash komutlarını Discord'a register eder.
- **listener/** — JDA olaylarını dinler (`SlashCommandInteractionEvent`,
  `CommandAutoCompleteInteractionEvent`). Listener ince tutulur: gelen olayı doğru
  handler'a yönlendirmek dışında iş mantığı içermez.
- **command/** — Her slash komutu için bir handler sınıfı. Handler, girdi doğrulaması,
  autocomplete önerileri ve Discord yanıtının (embed/mesaj) oluşturulmasından sorumludur.
  İş mantığı servistedir.
- **service/** — Uygulama iş mantığı. Şampiyon adı normalizasyonu, şampiyon çözümü,
  autocomplete filtreleme ve eksik veri durumlarının ele alınması burada olur.
- **repository/** — Statik JSON dosyalarını okuyup nesnelere dönüştüren veri erişim katmanı.
  JSON, uygulama açılışında bir kez okunup bellekte tutulur (cache).
- **model/** — Veri sınıfları (DTO/record). JSON şemasıyla birebir eşleşen alanlar.
- **util/** — Yardımcılar (ör. şampiyon adı normalizasyonu, embed renk sabitleri).

## Klasör Yapısı

Paket kökü: `com.vbt.lolbot`.

```
discord-bot-claude/
├── CLAUDE.md
├── pom.xml                        # Maven (veya build.gradle)
├── README.md
└── src/
    ├── main/
    │   ├── java/com/vbt/lolbot/
    │   │   ├── LolBotApplication.java        # Spring Boot giriş noktası (@SpringBootApplication)
    │   │   ├── config/
    │   │   │   ├── JdaConfig.java             # JDA @Bean, intent'ler, listener kaydı
    │   │   │   ├── BotProperties.java         # @ConfigurationProperties (token, guildId vb.)
    │   │   │   └── SlashCommandRegistrar.java # Komutları Discord'a upsert eder
    │   │   ├── listener/
    │   │   │   └── SlashCommandListener.java  # ListenerAdapter, slash + autocomplete dispatch
    │   │   ├── command/
    │   │   │   ├── SlashCommand.java          # Ortak arayüz (getName, getData, execute, autocomplete)
    │   │   │   └── ChampionCommand.java       # /champion handler (+ autocomplete)
    │   │   ├── service/
    │   │   │   └── ChampionService.java
    │   │   ├── repository/
    │   │   │   └── ChampionRepository.java    # JSON okuma + bellek içi cache
    │   │   ├── model/
    │   │   │   └── Champion.java
    │   │   └── util/
    │   │       ├── ChampionNameNormalizer.java
    │   │       └── EmbedColors.java
    │   └── resources/
    │       ├── application.yml
    │       └── data/
    │           └── champions.json            # Şampiyon verisi (statik) — tek veri kaynağı
    └── test/
        └── java/com/vbt/lolbot/
            ├── service/ChampionServiceTest.java
            ├── repository/ChampionRepositoryTest.java
            └── util/ChampionNameNormalizerTest.java
```

## Slash Komutlarının İşlenmesi (JDA)

### 1. Komut Tanımı ve Register

Slash komutları Discord'a **açılışta** kaydedilir. Geliştirme sırasında hızlı yayılım için
guild-scoped (`guild.updateCommands()`), production'da global (`jda.updateCommands()`)
register tercih edilir. Register kodu `SlashCommandRegistrar` içinde toplanır.

`/champion` komutu tek bir **zorunlu, autocomplete'li string option** alır:

```java
// OptionData(type, name, description, required, autoComplete)
Commands.slash("champion", "Bir şampiyon için rün, eşya ve ipucu önerilerini gösterir")
    .addOptions(new OptionData(
        OptionType.STRING, "champion", "Şampiyon adı (ör. vayne)", true, true));
```

> Son parametredeki `true`, o seçenek için **autocomplete**'i açar. Bunu açmadan
> `onCommandAutoCompleteInteraction` tetiklenmez.

### 2. Olayın Yönlendirilmesi

`SlashCommandListener`, `ListenerAdapter`'ı extend eder ve iki olayı yönlendirir:
komut çalıştırma (`onSlashCommandInteraction`) ve autocomplete
(`onCommandAutoCompleteInteraction`). Handler'lar bir `Map<String, SlashCommand>`
içinde tutulur; Spring bu bean'leri otomatik enjekte eder.

```java
@Override
public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
    SlashCommand command = commands.get(event.getName());
    if (command != null) {
        command.execute(event);
    }
}

@Override
public void onCommandAutoCompleteInteraction(CommandAutoCompleteInteractionEvent event) {
    SlashCommand command = commands.get(event.getName());
    if (command != null) {
        command.autocomplete(event);
    }
}
```

### 3. Handler'ın Çalışması (execute + autocomplete)

```java
@Override
public void execute(SlashCommandInteractionEvent event) {
    event.deferReply().queue();
    String query = event.getOption("champion").getAsString();

    championService.find(query).ifPresentOrElse(
        champion -> event.getHook().sendMessageEmbeds(buildEmbed(champion)).queue(),
        () -> event.getHook()
            .sendMessage("**%s** için veri bulunamadı.".formatted(query)).queue()
    );
}

@Override
public void autocomplete(CommandAutoCompleteInteractionEvent event) {
    if (!"champion".equals(event.getFocusedOption().getName())) {
        event.replyChoices().queue();
        return;
    }
    String typed = event.getFocusedOption().getValue();
    List<Command.Choice> choices = championService.suggest(typed).stream()
        .map(c -> new Command.Choice(c.name(), c.id()))  // etiket: ad, değer: id
        .toList();
    event.replyChoices(choices).queue();  // en fazla 25 seçenek
}
```

### Zengin Embed

`/champion` yanıtı `EmbedBuilder` ile oluşturulur:

- **Başlık:** `name — title` (ör. "Vayne — Gece Avcısı")
- **Açıklama:** rol satırı `🎭 Nişancı • Suikastçı` (`tags`'ten)
- **Thumbnail:** şampiyon ikonu (`image`); **büyük görsel:** splash art
  (`Champion.splashUrl()`, `setImage` ile embed'in altında tam boy)
- **Field'lar:** "🔮 Önerilen Rünler" ve "⚔️ Çekirdek Eşyalar" yan yana (inline) +
  boş inline field ile hizalama; "💡 İpuçları" tam genişlikte
- **Renk:** `util/EmbedColors.PRIMARY`; **footer:** kürasyonluysa "League of Legends",
  değilse "League of Legends • kürasyon yakında"

### Kurallar

- **3 saniye kuralı:** Discord etkileşime 3 saniye içinde yanıt bekler. `deferReply()`
  kullanıp `event.getHook()` üzerinden yanıt verilir.
- **Autocomplete hızlı olmalı:** Discord autocomplete yanıtı için ~3 saniye tanır ve
  **en fazla 25 seçenek** gösterir. Autocomplete asla `deferReply` kullanmaz; doğrudan
  `replyChoices(...)` ile yanıtlar. Filtreleme bellek içi veri üzerinden yapılır.
- **`null` option'a dikkat:** Opsiyonel option'larda `getOption(...) != null` kontrol edilir.
- **Kullanıcıya asla stacktrace gösterme:** Hata durumunda anlaşılır Türkçe mesaj dönülür,
  teknik detay log'a yazılır.

## Veri Katmanı (Statik JSON)

- Tüm şampiyon verisi `src/main/resources/data/champions.json` içinde tutulur. Dosyanın
  kökü bir **JSON dizisidir** (obje sarmalayıcı yok).
- **Üretim:** Dosyanın roster'ı (id/name/title/image) `scripts/generate_champions.py` ile
  Riot Data Dragon'un **resmi statik** dosyasından (tr_TR, sürüm 14.13.1) tek seferlik üretilir.
  Bu bir dev-only araçtır; **bot runtime'ı ağa çıkmaz**, yalnızca üretilen JSON'u okur (scraping yok).
  Kürasyon alanları (`recommendedRunes` / `coreItems` / `tips`) ddragon'da yoktur: elle doldurulur,
  doldurulmayanlarda jenerik placeholder metin bulunur. Script idempotenttir — tekrar
  çalıştırıldığında kürasyonlu kayıtları ezmez (bkz. `is_curated`).
- `ChampionRepository` bu dosyayı **uygulama açılışında bir kez** okur (`@PostConstruct`)
  ve bellekte tutar. Her komutta diskten tekrar okuma yapılmaz.
- JSON okuma için Jackson (`ObjectMapper`) kullanılır. Not: non-web bir Spring Boot
  uygulamasında (spring-web yok) `ObjectMapper` auto-configure **edilmez**; bu yüzden
  repository kendi `ObjectMapper` örneğini oluşturur.
- Repository iki dizin tutar: autocomplete için dosya sırasını koruyan tam liste, ve hızlı
  arama için normalize edilmiş **id + ad** → şampiyon `Map`'i.
- Model sınıfı JSON şemasıyla birebir eşleşir. Değişmez veri için Java `record` kullanılır.

Örnek `champions.json` şeması:

```json
[
  {
    "id": "vayne",
    "name": "Vayne",
    "title": "Gece Avcısı",
    "image": "https://ddragon.leagueoflegends.com/cdn/14.13.1/img/champion/Vayne.png",
    "tags": ["Nişancı", "Suikastçı"],
    "recommendedRunes": ["Ölümcül Tempo", "Zafer", "Efsane: Çeviklik"],
    "coreItems": ["Kraken Katili", "Mahvolmuş Kralın Kılıcı"],
    "tips": "Takım savaşlarında Q ile yeniden pozisyon al; duvar kenarlarında E ile sersemlet."
  }
]
```

Alanlar:

- `id` (string) — şampiyon anahtarı (ör. "vayne").
- `name` (string) — görünen ad (ör. "Vayne").
- `title` (string) — unvan (ör. "Gece Avcısı").
- `image` (string) — şampiyon ikon URL'i (embed thumbnail); splash URL'i bundan türetilir.
- `tags` (string listesi) — roller/sınıflar (Türkçe; ddragon'dan üretilir).
- `recommendedRunes` (string listesi) — önerilen rünler.
- `coreItems` (string listesi) — çekirdek eşyalar.
- `tips` (string) — genel ipucu metni.

- **Şampiyon adı normalizasyonu:** Kullanıcı `Vayne`, `vayne`, `VAYNE` girebilir.
  `ChampionNameNormalizer` girdiyi lowercase + boşluk/özel karakter temizliği ile
  normalize eder; arama normalize edilmiş id veya ad üzerinden yapılır.
- **Autocomplete kaynağı:** Öneriler `name` alanı üzerinden (büyük/küçük harf duyarsız,
  substring) filtrelenir ve en fazla 25 sonuç döner. `Choice` etiketi `name`, değeri `id`.
- **Eksik veri:** Şampiyon bulunamazsa exception fırlatılmaz; servis `Optional.empty()`
  döner ve handler kullanıcıya nazik bir "veri yok" mesajı gösterir.

## Kod Stili Kuralları

- **Java sürümü:** 17+ özellikleri (record, switch expression, text block, `var` yerinde) serbest.
- **İsimlendirme:** Sınıflar `PascalCase`, metot/değişken `camelCase`, sabitler `UPPER_SNAKE_CASE`,
  paketler tamamı küçük harf.
- **Dependency injection:** Yalnızca **constructor injection**. `@Autowired` alanına enjeksiyon
  kullanılmaz. Bağımlılıklar `final`.
- **Immutability:** Mümkün olan her yerde `final` ve `record`. Model sınıfları değişmez.
- **Katman sınırları:** Listener → command → service → repository yönünde bağımlılık akar.
  Ters yönde bağımlılık kurulmaz. Repository JDA tiplerini bilmez; service Discord'a yanıt yazmaz.
- **JDA çağrıları:** REST çağrıları asenkron `.queue()` ile yapılır; `.complete()` (blocking)
  yalnızca gerekçesi varsa ve ana event thread dışında kullanılır.
- **Null güvenliği:** Public metotlarda girdi doğrulanır; "yok" durumları için `Optional`.
- **Loglama:** SLF4J (`private static final Logger log = LoggerFactory.getLogger(...)`).
  `System.out.println` kullanılmaz. Token gibi sırlar loglanmaz.
- **Sabitler:** Sihirli string/sayı yerine adlandırılmış sabitler (embed renkleri, komut adları).
- **Yorumlar:** Gereksiz yorum yerine açık isimlendirme. Yorum yazılacaksa *neden*i anlatır.
- **Format:** Girinti 4 boşluk; satır uzunluğu ~120 karakter hedeflenir.

## Konfigürasyon

`application.yml` içinde sırlar tutulmaz; token ortam değişkeninden okunur:

```yaml
bot:
  token: ${DISCORD_BOT_TOKEN}
  guild-id: ${DISCORD_GUILD_ID:}   # geliştirmede guild-scoped register için
```

`BotProperties` (`@ConfigurationProperties(prefix = "bot")`) ile tip güvenli erişilir.

## Test

- İş mantığı testleri (`ChampionService`, `ChampionNameNormalizer`, `ChampionRepository`)
  JUnit 5 ile yazılır ve Discord/JDA'ya bağlı olmadan çalışır — bu yüzden iş mantığı
  servislerde/repository'de tutulur, komut handler'ları ince kalır.
- `ChampionRepository` testi gerçek `champions.json`'u yükleyerek şema/parse regresyonlarında
  build'i kırar (Spring context yüklenmeden JDA/token gerektirmez).
- Yeni bir komut eklerken en az bir mutlu yol + bir "veri yok" senaryosu; autocomplete
  varsa bir filtreleme senaryosu test edilir.

## Yeni Slash Komutu Nasıl Eklenir

1. `command/` altında `SlashCommand` arayüzünü implemente eden yeni bir `@Component` yaz.
2. `getName()` ve komut verisini (`getData()` / `Commands.slash(...)`) tanımla.
   Autocomplete gerekiyorsa option'ı `autoComplete=true` ile ekle ve `autocomplete(...)`
   metodunu override et (varsayılan implementasyon boş yanıt döner).
3. Gerekiyorsa ilgili iş mantığını `service/` altında bir servise koy.
4. `SlashCommandRegistrar`'a komut verisini ekle (upsert listesine dahil et).
5. Listener otomatik yönlendirir (Spring bean olarak toplanır) — ekstra kayıt gerekmez.
6. Testini yaz.

## Yaygın Komutlar

Projede Maven wrapper (`mvnw`) dahildir; global `mvn` kurulumu gerekmez.

```bash
./mvnw spring-boot:run     # botu çalıştır
./mvnw test                # testleri çalıştır
./mvnw clean package       # jar üret
```

Çalıştırmadan önce `DISCORD_BOT_TOKEN` ortam değişkeni set edilmelidir
(geliştirmede ayrıca `DISCORD_GUILD_ID`).
