package com.ikea.range.catalog.common.search;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class DamerauLevenshteinFuzzyMatcherTest {

    private final FuzzyMatcher matcher = new DamerauLevenshteinFuzzyMatcher();

    @Test
    void identicalTokensScorePerfect() {
        assertThat(matcher.similarity("cream", "cream")).isEqualTo(1.0);
    }

    @Test
    void singleSubstitutionCostsOneEdit() {
        // "salmon" -> "salmen": one substitution over 6 chars.
        assertThat(matcher.similarity("salmon", "salmen")).isEqualTo(1.0 - 1.0 / 6, within(1e-9));
    }

    @Test
    void singleInsertionCostsOneEdit() {
        // "cream" -> "creams": one insertion over 6 chars.
        assertThat(matcher.similarity("cream", "creams")).isEqualTo(1.0 - 1.0 / 6, within(1e-9));
    }

    @Test
    void singleDeletionCostsOneEdit() {
        // "cream" -> "ceam": one deletion over 5 chars.
        assertThat(matcher.similarity("ceam", "cream")).isEqualTo(0.8, within(1e-9));
    }

    @Test
    void adjacentTranspositionCostsOneEdit() {
        // "ceram" -> "cream": a single swap of neighbours (plain Levenshtein would cost 2).
        assertThat(matcher.similarity("ceram", "cream")).isEqualTo(0.8, within(1e-9));
    }

    @Test
    void twoEditsScoreLower() {
        // "crm" -> "cream": 2 edits over 5 chars.
        assertThat(matcher.similarity("crm", "cream")).isEqualTo(0.6, within(1e-9));
    }

    @Test
    void unrelatedTokensScoreLow() {
        assertThat(matcher.similarity("tea", "jam")).isLessThan(0.6);
    }

    @Test
    void floorAtBoundaryStillReturnsScore() {
        // Exactly reaches the floor (0.6), so it is kept.
        assertThat(matcher.similarity("crm", "cream", 0.6)).isEqualTo(0.6, within(1e-9));
    }

    @Test
    void floorShortCircuitsWhenUnreachable() {
        // Needs <= 0 edits to hit 0.9 over 5 chars, but there are 2 -> 0.
        assertThat(matcher.similarity("crm", "cream", 0.9)).isZero();
    }

    @Test
    void lengthGapShortCircuitsImpossibleMatch() {
        // 6-char length gap can never satisfy floor 0.6 -> exits before the DP.
        assertThat(matcher.similarity("tea", "meatballs", 0.6)).isZero();
    }

    @Test
    void defaultMethodComputesFullSimilarity() {
        assertThat(matcher.similarity("crm", "cream")).isEqualTo(matcher.similarity("crm", "cream", 0.0));
    }

    @Test
    void handlesEmptyAndNullTokens() {
        assertThat(matcher.similarity("", "cream")).isZero();
        assertThat(matcher.similarity("cream", "")).isZero();
        assertThat(matcher.similarity(null, "cream")).isZero();
        assertThat(matcher.similarity("cream", null)).isZero();
    }
}
