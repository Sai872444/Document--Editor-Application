package com.documenteditor.patterns.strategy;

import java.util.regex.Pattern;

public class AdvancedWordCountStrategy implements WordCountStrategy {
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}\\p{M}]+");

    @Override
    public int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        
        int count = 0;
        java.util.regex.Matcher matcher = WORD_PATTERN.matcher(text);
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    @Override
    public String getDescription() {
        return "Advanced word count (Unicode-aware)";
    }
}