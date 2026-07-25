package com.ikea.range.catalog.common.search;

import org.springframework.stereotype.Component;

// Damerau-Levenshtein (Optimal String Alignment) similarity. Counts an adjacent letter swap
// ("meat" -> "maet") as a single edit. Distance is normalized to a 0..1 similarity so short and
// long words are comparable. Two early exits keep hopeless comparisons cheap: a length-gap check
// before any work, and a per-row cutoff that abandons the DP once it can't beat the floor.
@Component
public class DamerauLevenshteinFuzzyMatcher implements FuzzyMatcher {

    @Override
    public double similarity(String a, String b, double floor) {
        if (a == null || b == null) {
            return 0.0;
        }
        if (a.equals(b)) {
            return 1.0;
        }
        int lenA = a.length();
        int lenB = b.length();
        if (lenA == 0 || lenB == 0) {
            return 0.0;
        }

        int maxLen = Math.max(lenA, lenB);
        // Largest edit distance that still yields similarity >= floor.
        int maxDistance = (int) Math.floor((1.0 - floor) * maxLen);

        // Impossible-match early exit: distance is at least the difference in length.
        if (Math.abs(lenA - lenB) > maxDistance) {
            return 0.0;
        }

        int distance = distanceWithin(a, b, maxDistance);
        if (distance > maxDistance) {
            return 0.0;
        }
        return 1.0 - ((double) distance / maxLen);
    }

    // OSA distance with three rolling rows (the transposition step looks back two rows).
    // Bails out with maxDistance + 1 as soon as an entire row exceeds the cutoff, since row
    // minima never decrease. O(a*b) worst case, O(b) space.
    private int distanceWithin(String a, String b, int maxDistance) {
        int lenB = b.length();
        int[] beforePrevious = new int[lenB + 1];
        int[] previous = new int[lenB + 1];
        int[] current = new int[lenB + 1];

        for (int j = 0; j <= lenB; j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            int rowMin = current[0];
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
                rowMin = Math.min(rowMin, value);
            }

            if (rowMin > maxDistance) {
                return maxDistance + 1;
            }

            int[] recycled = beforePrevious;
            beforePrevious = previous;
            previous = current;
            current = recycled;
        }
        return previous[lenB];
    }
}
