package com.documenteditor.patterns.strategy;

public class SimpleWordCountStrategy implements WordCountStrategy {
    @Override
    public int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    @Override
    public String getDescription() {
        return "Simple word count (space-separated)";
    }
}