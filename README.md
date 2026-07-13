# LoL Champion Discord Bot

League of Legends şampiyonları için rün, çekirdek eşya ve ipucu önerileri gösteren bir
Discord botu. Spring Boot + JDA ile yazılmıştır. Veri **statik JSON** dosyasından okunur
(web scraping yoktur).

## Komut

```
/champion champion:<şampiyon>
```

Örnek: `/champion vayne` → Vayne için önerilen rünleri, çekirdek eşyaları ve ipucunu
şampiyon görselinin thumbnail olarak eklendiği zengin bir embed olarak döner.

Komut **autocomplete** destekler: kullanıcı yazarken `champions.json`'daki `name` alanına
göre eşleşen şampiyonlar listelenir (en fazla 25 öneri).

## Çalıştırma

Ön koşul: JDK 17+ (wrapper dahil olduğu için ayrı Maven gerekmez).

```bash
export DISCORD_BOT_TOKEN="..."      # zorunlu
export DISCORD_GUILD_ID="..."       # geliştirmede önerilir (anında komut yayılımı)

./mvnw spring-boot:run
```

Testler:

```bash
./mvnw test
```

## Veri

Şampiyonlar `src/main/resources/data/champions.json` içinde bir JSON dizisi olarak tutulur.
Alanlar: `id`, `name`, `title`, `image`, `recommendedRunes`, `coreItems`, `tips`.

Roster (id/name/title/image), Riot Data Dragon'un resmi statik dosyasından tek seferlik
bir script ile üretilir (bot çalışırken ağa çıkmaz):

```bash
python3 scripts/generate_champions.py
```

Kürasyon alanları (`recommendedRunes`, `coreItems`, `tips`) elle doldurulur; script
kürasyonlu kayıtları ezmez, yalnızca placeholder'lı yeni şampiyonları günceller.

## Mimari

Ayrıntılı mimari, klasör yapısı ve kod stili kuralları için [CLAUDE.md](CLAUDE.md).
