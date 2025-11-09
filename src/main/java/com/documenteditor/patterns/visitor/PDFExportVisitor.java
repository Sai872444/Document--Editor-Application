package com.documenteditor.patterns.visitor;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.patterns.singleton.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PDFExportVisitor implements DocumentVisitor {
    private PDDocument document;
    private PDPage currentPage;
    private PDPageContentStream contentStream;
    private float yPosition;
    private float margin;
    private float lineHeight;
    private List<String> errors;
    private Logger logger;

    public PDFExportVisitor() {
        this.document = new PDDocument();
        this.errors = new ArrayList<>();
        this.logger = Logger.getInstance();
        this.margin = 50;
        this.lineHeight = 14;
    }

    @Override
    public String visit(Document document) {
        try {
            // Create first page
            createNewPage();
            yPosition = currentPage.getMediaBox().getHeight() - margin;
            
            // Add title
            addTitle(document.getTitle());
            
            // Process all elements
            for (var element : document.getElements()) {
                element.accept(this);
            }
            
            closeContentStream();
            logger.info("PDF document created successfully");
            return "PDF_EXPORT_SUCCESS";
            
        } catch (IOException e) {
            String errorMsg = "Failed to create PDF: " + e.getMessage();
            logger.error(errorMsg);
            errors.add(errorMsg);
            return "PDF_EXPORT_FAILED";
        }
    }

    @Override
    public String visit(Paragraph paragraph) {
        try {
            checkPageSpace(3); // Reserve space for paragraph
            
            contentStream.setFont(PDType1Font.HELVETICA, 12);
            contentStream.beginText();
            contentStream.newLineAtOffset(margin, yPosition);
            
            String text = paragraph.getText();
            String[] words = text.split(" ");
            StringBuilder line = new StringBuilder();
            
            for (String word : words) {
                String testLine = line.length() == 0 ? word : line + " " + word;
                float width = PDType1Font.HELVETICA.getStringWidth(testLine) / 1000 * 12;
                
                if (width < (currentPage.getMediaBox().getWidth() - 2 * margin)) {
                    line.append(line.length() == 0 ? "" : " ").append(word);
                } else {
                    if (line.length() > 0) {
                        contentStream.showText(line.toString());
                        contentStream.newLineAtOffset(0, -lineHeight);
                        yPosition -= lineHeight;
                        checkPageSpace(1);
                    }
                    line = new StringBuilder(word);
                }
            }
            
            if (line.length() > 0) {
                contentStream.showText(line.toString());
                yPosition -= lineHeight;
            }
            
            contentStream.endText();
            yPosition -= lineHeight; // Add spacing after paragraph
            
            return "PARAGRAPH_ADDED";
        } catch (IOException e) {
            String errorMsg = "Failed to add paragraph to PDF: " + e.getMessage();
            logger.error(errorMsg);
            errors.add(errorMsg);
            return "PARAGRAPH_FAILED";
        }
    }

    @Override
    public String visit(Headline headline) {
        try {
            checkPageSpace(4); // Reserve space for headline
            
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, getHeadlineFontSize(headline.getLevel()));
            contentStream.beginText();
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText(headline.getText());
            contentStream.endText();
            
            yPosition -= getHeadlineFontSize(headline.getLevel()) + 5;
            yPosition -= lineHeight; // Add spacing
            
            return "HEADLINE_ADDED";
        } catch (IOException e) {
            String errorMsg = "Failed to add headline to PDF: " + e.getMessage();
            logger.error(errorMsg);
            errors.add(errorMsg);
            return "HEADLINE_FAILED";
        }
    }

    @Override
    public String visit(Image image) {
        try {
            checkPageSpace(6); // Reserve space for image placeholder
            
            contentStream.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
            contentStream.beginText();
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText("[Image: " + image.getFilename() + "]");
            if (!image.getAltText().isEmpty()) {
                contentStream.newLineAtOffset(0, -lineHeight);
                contentStream.showText("Alt Text: " + image.getAltText());
                yPosition -= lineHeight;
            }
            contentStream.newLineAtOffset(0, -lineHeight);
            contentStream.showText("Dimensions: " + image.getWidth() + "x" + image.getHeight());
            contentStream.endText();
            
            yPosition -= lineHeight * 2; // Add spacing after image placeholder
            
            return "IMAGE_PLACEHOLDER_ADDED";
        } catch (IOException e) {
            String errorMsg = "Failed to add image placeholder to PDF: " + e.getMessage();
            logger.error(errorMsg);
            errors.add(errorMsg);
            return "IMAGE_FAILED";
        }
    }

    private void createNewPage() throws IOException {
        if (contentStream != null) {
            contentStream.close();
        }
        currentPage = new PDPage();
        document.addPage(currentPage);
        contentStream = new PDPageContentStream(document, currentPage);
        yPosition = currentPage.getMediaBox().getHeight() - margin;
    }

    private void closeContentStream() throws IOException {
        if (contentStream != null) {
            contentStream.close();
            contentStream = null;
        }
    }

    private void checkPageSpace(int linesNeeded) throws IOException {
        if (yPosition < (margin + (linesNeeded * lineHeight))) {
            createNewPage();
        }
    }

    private float getHeadlineFontSize(int level) {
        switch (level) {
            case 1: return 24;
            case 2: return 20;
            case 3: return 16;
            case 4: return 14;
            case 5: return 12;
            case 6: return 11;
            default: return 12;
        }
    }

    private void addTitle(String title) throws IOException {
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
        contentStream.beginText();
        contentStream.newLineAtOffset(margin, yPosition);
        contentStream.showText(title);
        contentStream.endText();
        yPosition -= 30; // Title spacing
    }

    public boolean saveToFile(String filename) {
        try {
            document.save(filename);
            document.close();
            logger.info("PDF saved to: " + filename);
            return true;
        } catch (IOException e) {
            String errorMsg = "Failed to save PDF to file: " + e.getMessage();
            logger.error(errorMsg);
            errors.add(errorMsg);
            return false;
        }
    }

    public List<String> getErrors() {
        return new ArrayList<>(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}