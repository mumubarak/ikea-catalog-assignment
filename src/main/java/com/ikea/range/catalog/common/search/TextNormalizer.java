package com.ikea.range.catalog.common.search;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

// Turns raw text into comparable tokens: strips accents, lower-cases, and splits on anything
// that isn't a letter or digit. Keeping this in one place means the matcher only ever sees
// clean, canonical words.
@Component
public class TextNormalizer {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_WORD = Pattern.compile("[^\\p{L}\\p{N}]+");

    // Accent-folded, lower-cased, trimmed form of the input ("Crème Brûlée" -> "creme brulee").
    public String normalize(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        String withoutAccents = DIACRITICS.matcher(decomposed).replaceAll("");
        return withoutAccents.toLowerCase(Locale.ROOT).trim();
    }

    // Normalized words, punctuation and repeated whitespace removed. Empty for blank input.
    public List<String> tokenize(String input) {
        String normalized = normalize(input);
        if (normalized.isEmpty()) {
            return List.of();
        }
        List<String> tokens = new ArrayList<>();
        for (String token : NON_WORD.split(normalized)) {
            if (!token.isEmpty()) {
                tokens.add(token);
            }
        }
        return tokens;
    }
}
