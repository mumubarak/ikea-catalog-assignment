package com.ikea.range.catalog.common.search;

import org.springframework.stereotype.Component;

// Fuzzy matcher using Damerau-Levenshtein (Optimal String Alignment) distance, scored per word.
// It counts a swap of two neighbouring letters ("meat" -> "maet") as a single edit. Exact, prefix
// and substring hits short-circuit the distance maths and rank highest.
@Component
public class DamerauLevenshteinFuzzyMatcher implements FuzzyMatcher {

    @Override
    public double score(String query, String text) {
        if (query == null || text == null) {
            return 0.0;
        }
        String q = query.toLowerCase().trim();
        if (q.isEmpty()) {
            return 0.0;
        }

        double best = 0.0;
        for (String token : text.toLowerCase().split("\\W+")) {
            if (!token.isEmpty()) {
                best = Math.max(best, tokenScore(q, token));
                if (best == 1.0) {
                    break;
                }
            }
        }
        return best;
    }

    private double tokenScore(String query, String token) {
        if (token.equals(query)) {
            return 1.0;
        }
        if (token.startsWith(query)) {
            return 0.9;
        }
        if (token.contains(query)) {
            return 0.8;
        }
        int distance = damerauLevenshtein(query, token);
        int longest = Math.max(query.length(), token.length());
        return 1.0 - ((double) distance / longest);
    }

    // Optimal String Alignment distance. Three rolling rows so the transposition step can look back
    // two rows: O(a*b) time, O(b) space.
    private int damerauLevenshtein(String a, String b) {
        int lenB = b.length();
        int[] beforePrevious = new int[lenB + 1];
        int[] previous = new int[lenB + 1];
        int[] current = new int[lenB + 1];

        for (int j = 0; j <= lenB; j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= lenB; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                int value = Math.min(
                        Math.min(current[j - 1] + 1, previous[j] + 1),
                        previous[j - 1] + cost);

                if (i > 1 && j > 1
                        && a.charAt(i - 1) == b.charAt(j - 2)
                        && a.charAt(i - 2) == b.charAt(j - 1)) {
                    value = Math.min(value, beforePrevious[j - 2] + 1);
                }
                current[j] = value;
            }
            int[] recycled = beforePrevious;
            beforePrevious = previous;
            previous = current;
            current = recycled;
        }
        return previous[lenB];
    }
}
