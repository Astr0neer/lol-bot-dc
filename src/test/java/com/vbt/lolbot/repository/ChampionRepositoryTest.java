package com.vbt.lolbot.repository;

import com.vbt.lolbot.model.Champion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * champions.json'un gerçekten parse edilip yüklenebildiğini doğrular. Bu test,
 * ObjectMapper kurulumu / JSON şeması bozulduğunda build'i kırar.
 */
class ChampionRepositoryTest {

    private final ChampionRepository repository = new ChampionRepository();

    @BeforeEach
    void loadData() {
        repository.load();
    }

    @Test
    void findsChampionByNameCaseInsensitively() {
        Optional<Champion> result = repository.find("VAYNE");

        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Vayne");
        assertThat(result.get().title()).isEqualTo("Gece Avcısı");
        assertThat(result.get().image()).startsWith("https://");
        assertThat(result.get().recommendedRunes()).isNotEmpty();
        assertThat(result.get().coreItems()).isNotEmpty();
        assertThat(result.get().tips()).isNotBlank();
    }

    @Test
    void findsChampionById() {
        assertThat(repository.find("kayn")).isPresent();
    }

    @Test
    void returnsEmptyForUnknownChampion() {
        assertThat(repository.find("bilinmeyen")).isEmpty();
    }

    @Test
    void loadsFullRoster() {
        // Roster tamamı üretildiğinde büyük olur (ddragon 14.13.1 ~167 şampiyon).
        assertThat(repository.findAll()).hasSizeGreaterThanOrEqualTo(160);
    }

    @Test
    void generatedRosterChampionIsPresent() {
        // Script'le eklenen, elle yazılmamış bir şampiyon.
        assertThat(repository.find("aatrox")).isPresent();
    }

    @Test
    void curatedChampionKeepsRealDataNotPlaceholder() {
        // Kürasyonlu kayıt, üretim sonrası placeholder ile ezilmemeli.
        Champion vayne = repository.find("vayne").orElseThrow();
        assertThat(vayne.recommendedRunes()).doesNotContain("Yakında eklenecek");
        assertThat(vayne.tips()).doesNotContain("yakında eklenecek");
    }
}
