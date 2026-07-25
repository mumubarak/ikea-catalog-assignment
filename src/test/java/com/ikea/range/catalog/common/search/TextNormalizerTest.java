package com.ikea.range.catalog.common.search;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TextNormalizerTest {

    private final TextNormalizer normalizer = new TextNormalizer();

    @Test
    void stripsAccentsAndLowerCases() {
        assertThat(normalizer.normalize("Crème Brûlée")).isEqualTo("creme brulee");
        assertThat(normalizer.normalize("Köttbullar")).isEqualTo("kottbullar");
        assertThat(normalizer.normalize("Smörgås")).isEqualTo("smorgas");
    }

    @Test
    void tokenizeSplitsOnPunctuationAndWhitespace() {
        assertThat(normalizer.tokenize("  Swedish  Meatballs!! ")).containsExactly("swedish", "meatballs");
        assertThat(normalizer.tokenize("plant-based, balls")).containsExactly("plant", "based", "balls");
    }

    @Test
    void tokenizeFoldsAccentsPerWord() {
        assertThat(normalizer.tokenize("Crème Brûlée")).containsExactly("creme", "brulee");
    }

    @Test
    void tokenizeReturnsEmptyForBlankOrNull() {
        assertThat(normalizer.tokenize("   ")).isEmpty();
        assertThat(normalizer.tokenize("")).isEmpty();
        assertThat(normalizer.tokenize(null)).isEmpty();
    }
}
