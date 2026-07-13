package com.vbt.lolbot.service;

import com.vbt.lolbot.model.Champion;
import com.vbt.lolbot.repository.ChampionRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChampionServiceTest {

    private final ChampionRepository repository = mock(ChampionRepository.class);
    private final ChampionService service = new ChampionService(repository);

    private static Champion champion(String id, String name) {
        return new Champion(id, name, "Unvan", "https://img/" + id + ".png",
                List.of("Nişancı"), List.of("Rün"), List.of("Eşya"), "İpucu");
    }

    @Test
    void findReturnsChampionWhenPresent() {
        Champion vayne = champion("vayne", "Vayne");
        when(repository.find("vayne")).thenReturn(Optional.of(vayne));

        assertThat(service.find("vayne")).contains(vayne);
    }

    @Test
    void findReturnsEmptyForBlankInput() {
        assertThat(service.find("")).isEmpty();
        assertThat(service.find(null)).isEmpty();
    }

    @Test
    void suggestFiltersByNameSubstringCaseInsensitively() {
        when(repository.findAll()).thenReturn(List.of(
                champion("vayne", "Vayne"),
                champion("varus", "Varus"),
                champion("garen", "Garen")));

        List<Champion> result = service.suggest("va");

        assertThat(result).extracting(Champion::name).containsExactly("Vayne", "Varus");
    }

    @Test
    void suggestReturnsAllForBlankInput() {
        when(repository.findAll()).thenReturn(List.of(
                champion("vayne", "Vayne"), champion("garen", "Garen")));

        assertThat(service.suggest("")).hasSize(2);
    }
}
