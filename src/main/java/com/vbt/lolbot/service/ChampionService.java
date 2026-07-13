package com.vbt.lolbot.service;

import com.vbt.lolbot.model.Champion;
import com.vbt.lolbot.repository.ChampionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Şampiyon iş mantığı. Discord/JDA'ya bağımlı değildir; bu sayede JUnit ile
 * doğrudan test edilebilir.
 */
@Service
public class ChampionService {

    /** Discord autocomplete en fazla 25 seçenek gösterebilir. */
    private static final int MAX_SUGGESTIONS = 25;

    private final ChampionRepository championRepository;

    public ChampionService(ChampionRepository championRepository) {
        this.championRepository = championRepository;
    }

    /**
     * Verilen sorgu (id veya ad) için şampiyonu bulur.
     *
     * @param query şampiyon id'si ya da adı
     * @return şampiyon; yoksa Optional.empty()
     */
    public Optional<Champion> find(String query) {
        if (query == null || query.isBlank()) {
            return Optional.empty();
        }
        return championRepository.find(query);
    }

    /**
     * Autocomplete için: adı verilen metni (büyük/küçük harf duyarsız) içeren
     * şampiyonları döner. Metin boşsa ilk {@value #MAX_SUGGESTIONS} şampiyon döner.
     */
    public List<Champion> suggest(String typed) {
        String q = typed == null ? "" : typed.toLowerCase(Locale.ROOT).trim();
        return championRepository.findAll().stream()
                .filter(c -> q.isEmpty() || c.name().toLowerCase(Locale.ROOT).contains(q))
                .limit(MAX_SUGGESTIONS)
                .toList();
    }
}
