package com.ikea.range.catalog.product.service;

import com.ikea.range.catalog.common.search.FuzzyMatcher;
import com.ikea.range.catalog.common.search.SearchProperties;
import com.ikea.range.catalog.common.search.TextNormalizer;
import com.ikea.range.catalog.product.model.Product;
import org.springframework.stereotype.Component;

import java.util.List;

// Computes how well a product matches a query. Each query word is scored against the product's
// name and category words; the per-word bests are averaged so every term has to pull its weight
// (a stray, unmatched term drags the score down). Name matches count more than category matches.
@Component
public class ProductSearchScorer {

    private static final double EXACT = 1.0;
    private static final double PREFIX = 0.95;
    private static final double SUBSTRING = 0.85;
    private static final double CATEGORY_WEIGHT = 0.8;

    private final TextNormalizer normalizer;
    private final FuzzyMatcher matcher;
    private final double floor;

    public ProductSearchScorer(TextNormalizer normalizer, FuzzyMatcher matcher, SearchProperties properties) {
        this.normalizer = normalizer;
        this.matcher = matcher;
        this.floor = properties.threshold();
    }

    public double relevance(String query, Product product) {
        List<String> queryTerms = normalizer.tokenize(query);
        if (queryTerms.isEmpty()) {
            return 0.0;
        }

        List<String> nameTokens = normalizer.tokenize(product.name());
        List<String> categoryTokens = normalizer.tokenize(product.category());

        double total = 0.0;
        for (String term : queryTerms) {
            double name = bestFieldScore(term, nameTokens);
            double category = bestFieldScore(term, categoryTokens) * CATEGORY_WEIGHT;
            total += Math.max(name, category);
        }
        return total / queryTerms.size();
    }

    private double bestFieldScore(String term, List<String> tokens) {
        double best = 0.0;
        for (String token : tokens) {
            best = Math.max(best, tokenScore(term, token));
            if (best == EXACT) {
                break;
            }
        }
        return best;
    }

    // Cheap exact/prefix/substring checks first; only fall back to fuzzy distance when needed.
    private double tokenScore(String term, String token) {
        if (token.equals(term)) {
            return EXACT;
        }
        if (token.startsWith(term)) {
            return PREFIX;
        }
        if (token.contains(term)) {
            return SUBSTRING;
        }
        return matcher.similarity(term, token, floor);
    }
}
