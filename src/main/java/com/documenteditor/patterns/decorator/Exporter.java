package com.documenteditor.patterns.decorator;

public interface Exporter {
    String export(String content);
    String getDescription();
}