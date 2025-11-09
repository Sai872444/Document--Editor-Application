package com.documenteditor.patterns.decorator;

public class HTMLExporter implements Exporter {
    @Override
    public String export(String content) {
        return content;
    }

    @Override
    public String getDescription() {
        return "Basic HTML Export";
    }
}