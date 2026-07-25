package com.ikea.range.catalog.common.search;

// Strategy for approximate matching of two normalized tokens. Swap the implementation to change
// the algorithm without touching the search code that depends on it.
public interface FuzzyMatcher {

    // Similarity in [0.0, 1.0]. Returns 0.0 as soon as the result is provably below `floor`,
    // which lets implementations abandon impossible matches early.
    double similarity(String a, String b, double floor);

    // Full similarity with no early-exit shortcut.
    default double similarity(String a, String b) {
        return similarity(a, b, 0.0);
    }
}
