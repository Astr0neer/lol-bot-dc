#!/usr/bin/env python3
"""champions.json üretici (dev-only).

Riot Data Dragon'un RESMİ STATİK dosyasından tüm şampiyonların
id/name/title/image verisini çekip src/main/resources/data/champions.json'a yazar.

Bu script bot runtime'ının parçası DEĞİLDİR; tek seferlik/elle çalıştırılır. Bot
çalışırken hiçbir ağ isteği yapmaz — yalnızca üretilen statik JSON'u okur.

Kürasyon alanları (recommendedRunes / coreItems / tips) ddragon'da yoktur:
- Mevcut champions.json'da elle doldurulmuş (kürasyonlu) kayıtlar KORUNUR.
- Diğer tüm şampiyonlara jenerik placeholder metin yazılır.

Kullanım:
    python3 scripts/generate_champions.py
"""

import json
import os
import urllib.request

# --- Sabitler -------------------------------------------------------------
VERSION = "14.13.1"          # Data Dragon sürümü (sabit — tekrarlanabilir çıktı)
LOCALE = "tr_TR"             # Türkçe ad/unvan
CHAMPION_JSON_URL = (
    f"https://ddragon.leagueoflegends.com/cdn/{VERSION}/data/{LOCALE}/champion.json"
)
IMAGE_BASE = f"https://ddragon.leagueoflegends.com/cdn/{VERSION}/img/champion"

# ddragon rol etiketlerinin Türkçe karşılıkları.
ROLE_TR = {
    "Assassin": "Suikastçı",
    "Fighter": "Savaşçı",
    "Mage": "Büyücü",
    "Marksman": "Nişancı",
    "Support": "Destek",
    "Tank": "Tank",
}

# Kürasyon yapılmamış şampiyonlar için jenerik placeholder değerleri.
PLACEHOLDER_RUNES = ["Yakında eklenecek"]
PLACEHOLDER_ITEMS = ["Yakında eklenecek"]
PLACEHOLDER_TIPS = "Bu şampiyon için detaylı rün, eşya ve ipucu önerileri yakında eklenecek."

# Repo kökü = bu dosyanın bir üst dizini
REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUTPUT_PATH = os.path.join(
    REPO_ROOT, "src", "main", "resources", "data", "champions.json"
)


def is_curated(entry: dict) -> bool:
    """Bir kaydın elle kürasyon edilip edilmediğini belirler.

    recommendedRunes dolu ve placeholder değilse kürasyonlu sayılır.
    """
    runes = entry.get("recommendedRunes") or []
    return len(runes) > 0 and runes != PLACEHOLDER_RUNES


def load_existing_curated() -> dict:
    """Mevcut champions.json'daki kürasyonlu kayıtları id -> entry olarak döner."""
    if not os.path.exists(OUTPUT_PATH):
        return {}
    with open(OUTPUT_PATH, encoding="utf-8") as f:
        existing = json.load(f)
    return {e["id"]: e for e in existing if is_curated(e)}


def fetch_champions() -> dict:
    """ddragon champion.json'u indirir ve 'data' bloğunu döner."""
    print(f"İndiriliyor: {CHAMPION_JSON_URL}")
    with urllib.request.urlopen(CHAMPION_JSON_URL, timeout=30) as resp:
        payload = json.load(resp)
    return payload["data"]


def build_records(ddragon_data: dict, curated: dict) -> list:
    records = []
    for champ in ddragon_data.values():
        champ_id = champ["id"].lower()  # "Garen" -> "garen"
        existing = curated.get(champ_id)
        records.append({
            "id": champ_id,
            "name": champ["name"],
            "title": champ["title"],
            "image": f"{IMAGE_BASE}/{champ['image']['full']}",
            "tags": [ROLE_TR.get(t, t) for t in champ.get("tags", [])],
            # Kürasyonlu ise koru; değilse placeholder.
            "recommendedRunes": existing["recommendedRunes"] if existing else PLACEHOLDER_RUNES,
            "coreItems": existing["coreItems"] if existing else PLACEHOLDER_ITEMS,
            "tips": existing["tips"] if existing else PLACEHOLDER_TIPS,
        })
    records.sort(key=lambda r: r["name"].casefold())
    return records


def main() -> None:
    curated = load_existing_curated()
    print(f"Korunan kürasyonlu kayıt sayısı: {len(curated)} "
          f"({', '.join(sorted(curated)) or 'yok'})")

    ddragon_data = fetch_champions()
    records = build_records(ddragon_data, curated)

    with open(OUTPUT_PATH, "w", encoding="utf-8") as f:
        json.dump(records, f, ensure_ascii=False, indent=4)
        f.write("\n")

    print(f"Yazıldı: {OUTPUT_PATH}")
    print(f"Toplam {len(records)} şampiyon.")


if __name__ == "__main__":
    main()
