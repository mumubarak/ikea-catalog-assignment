package com.ikea.range.catalog.common.search;

// Strategy for approximate text matching. Swap the implementation to change the search algorithm
// without touching the search service.
public interface FuzzyMatcher {

    // Relevance of a query against some text, from 0.0 (no match) to 1.0 (exact).
    double score(String query, String text);
}
