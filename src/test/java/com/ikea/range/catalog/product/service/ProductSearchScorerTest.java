package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.search.DamerauLevenshteinFuzzyMatcher;
import com.ikea.range.catalog.common.search.SearchProperties;
import com.ikea.range.catalog.common.search.TextNormalizer;
import com.ikea.range.catalog.product.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class ProductSearchScorerTest {

    private final ProductSearchScorer scorer = new ProductSearchScorer(
            new TextNormalizer(), new DamerauLevenshteinFuzzyMatcher(), new SearchProperties(0.6));

    private final Product meatballs = product("Swedish Meatballs", "Food");

    @Test
    void exactWordScoresTop() {
        assertThat(scorer.relevance("meatballs", meatballs)).isEqualTo(1.0);
    }

    @Test
    void prefixIsBoosted() {
        assertThat(scorer.relevance("meat", meatballs)).isEqualTo(0.95, within(1e-9));
    }

    @Test
    void substringIsBoosted() {
        assertThat(scorer.relevance("ball", meatballs)).isEqualTo(0.85, within(1e-9));
    }

    @Test
    void toleratesTypo() {
        assertThat(scorer.relevance("meatbals", meatballs)).isGreaterThanOrEqualTo(0.6);
    }

    @Test
    void multiWordQueryAveragesTerms() {
        // Both terms match the name exactly, so the average is a perfect score.
        assertThat(scorer.relevance("swedish meatballs", meatballs)).isEqualTo(1.0);
    }

    @Test
    void strayUnmatchedTermDragsScoreDown() {
        // "meatballs" is perfect but "zzzzz" matches nothing -> average falls below the threshold.
        assertThat(scorer.relevance("meatballs zzzzz", meatballs)).isLessThan(0.6);
    }

    @Test
    void categoryMatchesCountLessThanName() {
        double name = scorer.relevance("meatballs", meatballs);
        double category = scorer.relevance("food", meatballs);
        assertThat(category).isLessThan(name);
        assertThat(category).isEqualTo(0.8, within(1e-9)); // exact category hit * 0.8 weight
    }

    @Test
    void normalizesAccentsBeforeMatching() {
        Product creme = product("Crème Brûlée", "Food");
        assertThat(scorer.relevance("creme", creme)).isEqualTo(1.0);
    }

    @Test
    void blankQueryScoresZero() {
        assertThat(scorer.relevance("   ", meatballs)).isZero();
    }

    private static Product product(String name, String category) {
        return new Product(UUID.randomUUID(), name, category,
                name + " description", new BigDecimal("10.00"), "https://ikea.com/x.jpg");
    }
}
