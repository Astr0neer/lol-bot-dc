# 🎮 LoL Champion Discord Bot

> League of Legends şampiyonları için rün, çekirdek eşya ve ipucu önerilerini
> `/champion` slash komutuyla, autocomplete ve zengin embed olarak sunan Discord botu.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F)
![JDA](https://img.shields.io/badge/JDA-5.0-5865F2)
![Data Dragon](https://img.shields.io/badge/Data-Data%20Dragon%2014.13.1-C8AA6E)
![No Scraping](https://img.shields.io/badge/veri-statik%20JSON%20(scraping%20yok)-informational)

Spring Boot + JDA ile yazılmıştır. Veri **statik JSON** dosyasından okunur; bot çalışırken
hiçbir web scraping veya runtime ağ çağrısı yapılmaz.

## ✨ Özellikler

- `/champion <şampiyon>` — rün, çekirdek eşya ve ipucu önerileri
- **Autocomplete** — yazarken şampiyon adına göre canlı öneri (167 şampiyon)
- **Zengin embed** — rol etiketleri, thumbnail ikon ve büyük splash art
- Şampiyon verisi Riot Data Dragon'dan tek seferlik script ile üretilir (tr_TR)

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
