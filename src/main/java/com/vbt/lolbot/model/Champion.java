package com.vbt.lolbot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Bir şampiyonu temsil eder. champions.json şemasıyla birebir eşleşir.
 *
 * @param id               şampiyon anahtarı (ör. "vayne")
 * @param name             görünen ad (ör. "Vayne")
 * @param title            unvan (ör. "Gece Avcısı")
 * @param image            şampiyon ikon URL'i (embed thumbnail)
 * @param tags             roller/sınıflar (ör. "Nişancı", "Suikastçı")
 * @param recommendedRunes önerilen rünler
 * @param coreItems        çekirdek eşyalar
 * @param tips             genel ipucu metni
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record Champion(
        String id,
        String name,
        String title,
        String image,
        List<String> tags,
        List<String> recommendedRunes,
        List<String> coreItems,
        String tips
) {

    /** İkon URL'inden ddragon dosya adını türetir (ör. ".../Zed.png" -> "Zed"). */
    public String imageFileId() {
        if (image == null || image.isBlank()) {
            return "";
        }
        String file = image.substring(image.lastIndexOf('/') + 1);
        return file.endsWith(".png") ? file.substring(0, file.length() - 4) : file;
    }

    /** Şampiyonun büyük splash görselinin URL'i (embed'de tam boy image). */
    public String splashUrl() {
        return "https://ddragon.leagueoflegends.com/cdn/img/champion/splash/"
                + imageFileId() + "_0.jpg";
    }
}
