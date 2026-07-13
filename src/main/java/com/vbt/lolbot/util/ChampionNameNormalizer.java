package com.vbt.lolbot.util;

import java.util.Locale;

/**
 * Şampiyon adlarını eşleştirme için tutarlı bir anahtara dönüştürür.
 * "Garen", " garen ", "Kai'Sa", "Dr. Mundo" gibi girdileri normalize eder.
 */
public final class ChampionNameNormalizer {

    private ChampionNameNormalizer() {
    }

    /**
     * Girdiyi lowercase yapar, harf ve rakam dışındaki tüm karakterleri
     * (boşluk, kesme işareti, nokta vb.) atarak normalize anahtar üretir.
     *
     * @param raw kullanıcı girdisi; null olabilir
     * @return normalize edilmiş anahtar; girdi null ise boş string
     */
    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
