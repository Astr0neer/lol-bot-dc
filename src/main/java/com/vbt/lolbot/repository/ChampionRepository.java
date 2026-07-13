package com.vbt.lolbot.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vbt.lolbot.model.Champion;
import com.vbt.lolbot.util.ChampionNameNormalizer;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Statik champions.json dosyasını okuyup bellekte tutan veri erişim katmanı.
 * Dosya uygulama açılışında bir kez okunur; her komutta diskten okuma yapılmaz.
 * Bu katman JDA tiplerini bilmez.
 */
@Repository
public class ChampionRepository {

    private static final Logger log = LoggerFactory.getLogger(ChampionRepository.class);
    private static final String DATA_PATH = "data/champions.json";

    // Non-web bir Spring Boot uygulamasında (spring-web yok) ObjectMapper auto-configure
    // edilmez; JSON okuma tek kullanım olduğundan kendi örneğimizi oluşturuyoruz.
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** Dosya sırasını koruyan tam liste (autocomplete için). */
    private List<Champion> champions = List.of();

    /** Normalize edilmiş id ve ad -> şampiyon (hızlı arama için). */
    private Map<String, Champion> byKey = Map.of();

    @PostConstruct
    void load() {
        ClassPathResource resource = new ClassPathResource(DATA_PATH);
        try (InputStream in = resource.getInputStream()) {
            Champion[] parsed = objectMapper.readValue(in, Champion[].class);
            this.champions = List.of(parsed);

            Map<String, Champion> index = new LinkedHashMap<>();
            for (Champion champion : champions) {
                // Hem id hem ad üzerinden aranabilsin.
                index.putIfAbsent(ChampionNameNormalizer.normalize(champion.id()), champion);
                index.putIfAbsent(ChampionNameNormalizer.normalize(champion.name()), champion);
            }
            this.byKey = Map.copyOf(index);
            log.info("{} şampiyon yüklendi ({})", champions.size(), DATA_PATH);
        } catch (IOException e) {
            throw new IllegalStateException("Şampiyon verisi yüklenemedi: " + DATA_PATH, e);
        }
    }

    /**
     * Verilen sorgu (id veya ad) için şampiyonu döner. Girdi normalize edilerek
     * aranır; bulunamazsa Optional.empty().
     */
    public Optional<Champion> find(String query) {
        return Optional.ofNullable(byKey.get(ChampionNameNormalizer.normalize(query)));
    }

    /** Tüm şampiyonlar (dosya sırasında). Autocomplete taraması için. */
    public List<Champion> findAll() {
        return champions;
    }
}
