package com.documenteditor.patterns.decorator;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;

public class MarkdownExporter implements Exporter {
    private Document document;
    
    public MarkdownExporter(Document document) {
        this.document = document;
    }
    
    @Override
    public String export(String content) {
        StringBuilder md = new StringBuilder();
        md.append("# ").append(document.getTitle()).append("\n\n");
        
        for (var element : document.getElements()) {
            if (element instanceof Headline) {
                Headline headline = (Headline) element;
                String prefix = "#".repeat(headline.getLevel());
                md.append(prefix).append(" ").append(headline.getText()).append("\n\n");
            } else if (element instanceof Paragraph) {
                Paragraph paragraph = (Paragraph) element;
                md.append(paragraph.getText()).append("\n\n");
            } else if (element instanceof Image) {
                Image image = (Image) element;
                md.append("![")
                  .append(image.getAltText())
                  .append("](")
                  .append(image.getFilename())
                  .append(")\n\n");
            }
        }
        
        return md.toString();
    }

    @Override
    public String getDescription() {
        return "Markdown Export";
    }
}