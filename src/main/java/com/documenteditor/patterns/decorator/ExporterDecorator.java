package com.documenteditor.patterns.decorator;

public abstract class ExporterDecorator implements Exporter {
    protected Exporter wrappedExporter;
    
    public ExporterDecorator(Exporter exporter) {
        this.wrappedExporter = exporter;
    }
    
    @Override
    public String export(String content) {
        return wrappedExporter.export(content);
    }
}