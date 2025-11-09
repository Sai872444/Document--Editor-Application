package com.documenteditor.service;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.patterns.decorator.Exporter;
import com.documenteditor.patterns.decorator.HTMLExporter;
import com.documenteditor.patterns.decorator.CSSDecorator;
import com.documenteditor.patterns.visitor.HTMLExportVisitor;
import com.documenteditor.patterns.visitor.PDFExportVisitor;
import com.documenteditor.patterns.singleton.Logger;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ExportService {
    private Logger logger;
    
    public ExportService() {
        this.logger = Logger.getInstance();
    }
    
    public boolean exportToHTML(Document document, String filename) {
        try {
            HTMLExportVisitor visitor = new HTMLExportVisitor();
            String html = document.accept(visitor);
            
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(html);
            }
            
            logger.info("Exported document to HTML: " + filename);
            return true;
        } catch (IOException e) {
            logger.error("Failed to export to HTML: " + e.getMessage());
            return false;
        }
    }
    
    public boolean exportToStyledHTML(Document document, String filename, String css) {
        try {
            HTMLExportVisitor visitor = new HTMLExportVisitor();
            String html = document.accept(visitor);
            
            Exporter exporter = new HTMLExporter();
            Exporter styledExporter = new CSSDecorator(exporter, css);
            String styledHtml = styledExporter.export(html);
            
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(styledHtml);
            }
            
            logger.info("Exported document to styled HTML: " + filename);
            return true;
        } catch (IOException e) {
            logger.error("Failed to export to styled HTML: " + e.getMessage());
            return false;
        }
    }
    
    public boolean exportToMarkdown(Document document, String filename) {
        try {
            StringBuilder markdown = new StringBuilder();
            
            // Document title as main header
            markdown.append("# ").append(document.getTitle()).append("\n\n");
            
            for (var element : document.getElements()) {
                if (element instanceof Headline) {
                    Headline headline = (Headline) element;
                    String hashes = "#".repeat(headline.getLevel());
                    markdown.append(hashes).append(" ").append(headline.getText()).append("\n\n");
                } else if (element instanceof Paragraph) {
                    Paragraph paragraph = (Paragraph) element;
                    markdown.append(paragraph.getText()).append("\n\n");
                } else if (element instanceof Image) {
                    Image image = (Image) element;
                    markdown.append("![")
                           .append(image.getAltText())
                           .append("](")
                           .append(image.getFilename())
                           .append(")\n\n");
                }
            }
            
            try (FileWriter writer = new FileWriter(filename)) {
                writer.write(markdown.toString());
            }
            
            logger.info("Exported document to Markdown: " + filename);
            return true;
        } catch (IOException e) {
            logger.error("Failed to export to Markdown: " + e.getMessage());
            return false;
        }
    }
    
    public boolean exportToPlainText(Document document, String filename) {
        try {
            StringBuilder text = new StringBuilder();
            text.append(document.getTitle()).append("\n");
            text.append("=".repeat(document.getTitle().length())).append("\n\n");
            
            for (var element : document.getElements()) {
                if (element instanceof Headline) {
                    Headline headline = (Headline) element;
                    text.append(headline.getText()).append("\n");
                    text.append("-".repeat(headline.getText().length())).append("\n\n");
                } else if (element instanceof Paragraph) {
                    Paragraph paragraph = (Paragraph) element;
                    text.append(paragraph.getText()).append("\n\n");
                } else if (element instanceof Image) {
                    Image image = (Image) element;
                    text.append("[Image: ").append(image.getFilename());
                    if (!image.getAltText().isEmpty()) {
                        text.append(" - ").append(image.getAltText());
                    }
                    text.append("]\n\n");
                }
            }
            
            Files.write(Paths.get(filename), text.toString().getBytes());
            logger.info("Exported document to plain text: " + filename);
            return true;
        } catch (IOException e) {
            logger.error("Failed to export to plain text: " + e.getMessage());
            return false;
        }
    }
    
    // New PDF Export method
    public boolean exportToPDF(Document document, String filename) {
        try {
            PDFExportVisitor visitor = new PDFExportVisitor();
            String result = document.accept(visitor);
            
            if ("PDF_EXPORT_SUCCESS".equals(result)) {
                boolean saved = visitor.saveToFile(filename);
                if (saved) {
                    logger.info("Exported document to PDF: " + filename);
                    return true;
                }
            }
            
            if (visitor.hasErrors()) {
                for (String error : visitor.getErrors()) {
                    logger.error("PDF Export Error: " + error);
                }
            }
            
            return false;
        } catch (Exception e) {
            logger.error("Failed to export to PDF: " + e.getMessage());
            return false;
        }
    }
}