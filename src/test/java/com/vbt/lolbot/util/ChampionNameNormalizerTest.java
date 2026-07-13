package com.vbt.lolbot.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChampionNameNormalizerTest {

    @Test
    void lowercasesAndTrims() {
        assertThat(ChampionNameNormalizer.normalize("  Garen ")).isEqualTo("garen");
    }

    @Test
    void stripsApostrophesAndSpaces() {
        assertThat(ChampionNameNormalizer.normalize("Kai'Sa")).isEqualTo("kaisa");
        assertThat(ChampionNameNormalizer.normalize("Dr. Mundo")).isEqualTo("drmundo");
    }

    @Test
    void handlesNull() {
        assertThat(ChampionNameNormalizer.normalize(null)).isEmpty();
    }
}
