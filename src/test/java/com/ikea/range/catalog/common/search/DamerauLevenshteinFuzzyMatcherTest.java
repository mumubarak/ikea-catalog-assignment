package com.ikea.range.catalog.common.search;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DamerauLevenshteinFuzzyMatcherTest {

    private final FuzzyMatcher matcher = new DamerauLevenshteinFuzzyMatcher();

    @Test
    void scoresExactWordAsPerfect() {
        assertThat(matcher.score("cream", "Whipped Cream")).isEqualTo(1.0);
    }

    @Test
    void returnsZeroForBlankOrNull() {
        assertThat(matcher.score("", "Cream")).isZero();
        assertThat(matcher.score(null, "Cream")).isZero();
        assertThat(matcher.score("cream", null)).isZero();
    }
}
