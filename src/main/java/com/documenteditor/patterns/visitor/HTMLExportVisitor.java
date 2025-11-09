package com.documenteditor.patterns.visitor;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;

public class HTMLExportVisitor implements DocumentVisitor {
    private StringBuilder htmlBuilder;

    public HTMLExportVisitor() {
        this.htmlBuilder = new StringBuilder();
    }

    @Override
    public String visit(Document document) {
        htmlBuilder.setLength(0);
        htmlBuilder.append("<!DOCTYPE html>\n");
        htmlBuilder.append("<html>\n");
        htmlBuilder.append("<head>\n");
        htmlBuilder.append("    <title>").append(escapeHtml(document.getTitle())).append("</title>\n");
        htmlBuilder.append("    <meta charset=\"UTF-8\">\n");
        htmlBuilder.append("</head>\n");
        htmlBuilder.append("<body>\n");
        htmlBuilder.append("    <h1>").append(escapeHtml(document.getTitle())).append("</h1>\n");
        
        for (var element : document.getElements()) {
            htmlBuilder.append(element.accept(this));
        }
        
        htmlBuilder.append("</body>\n");
        htmlBuilder.append("</html>");
        return htmlBuilder.toString();
    }

    @Override
    public String visit(Paragraph paragraph) {
        return "    <p>" + escapeHtml(paragraph.getText()) + "</p>\n";
    }

    @Override
    public String visit(Headline headline) {
        String tag = "h" + headline.getLevel();
        return "    <" + tag + ">" + escapeHtml(headline.getText()) + "</" + tag + ">\n";
    }

    @Override
    public String visit(Image image) {
        return "    <img src=\"" + escapeHtml(image.getFilename()) + 
               "\" width=\"" + image.getWidth() + 
               "\" height=\"" + image.getHeight() + 
               "\" alt=\"" + escapeHtml(image.getAltText()) + "\">\n";
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}