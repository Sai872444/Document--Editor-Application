package com.documenteditor.patterns.strategy;

public interface WordCountStrategy {
    int countWords(String text);
    String getDescription();
}