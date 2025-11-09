package com.documenteditor.model;

import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.exception.InvalidElementException;
import com.documenteditor.patterns.visitor.WordCountVisitor;
import com.documenteditor.patterns.visitor.HTMLExportVisitor;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

public class DocumentTest {
    private Document document;

    @Before
    public void setUp() {
        document = new Document("Test Document");
    }

    @Test
    public void testDocumentCreation() {
        assertNotNull(document);
        assertEquals("Test Document", document.getTitle());
        assertNotNull(document.getId());
        assertFalse(document.getId().isEmpty());
        assertTrue(document.getElements().isEmpty());
        assertFalse(document.isModified());
    }

    @Test
    public void testAddParagraph() {
        Paragraph paragraph = new Paragraph("This is a test paragraph.");
        document.addElement(paragraph);

        assertEquals(1, document.getElements().size());
        assertTrue(document.isModified());
        assertEquals(paragraph, document.getElements().get(0));
    }

    @Test
    public void testAddHeadline() throws InvalidElementException {
        Headline headline = new Headline("Test Headline", 2);
        document.addElement(headline);

        assertEquals(1, document.getElements().size());
        assertEquals(headline, document.getElements().get(0));
        assertEquals("Test Headline", headline.getText());
        assertEquals(2, headline.getLevel());
    }

    @Test
    public void testAddImage() {
        Image image = new Image("test.jpg", 800, 600, "Test Image");
        document.addElement(image);

        assertEquals(1, document.getElements().size());
        assertEquals(image, document.getElements().get(0));
        assertEquals("test.jpg", image.getFilename());
        assertEquals(800, image.getWidth());
        assertEquals(600, image.getHeight());
        assertEquals("Test Image", image.getAltText());
    }

    @Test
    public void testRemoveElement() {
        Paragraph paragraph = new Paragraph("Test paragraph");
        document.addElement(paragraph);
        assertEquals(1, document.getElements().size());

        document.removeElement(paragraph.getId());
        assertEquals(0, document.getElements().size());
        assertTrue(document.isModified());
    }

    @Test
    public void testRemoveNonExistentElement() {
        document.removeElement("non-existent-id");
        assertEquals(0, document.getElements().size());
    }

    @Test
    public void testSetTitle() {
        document.setTitle("New Title");
        assertEquals("New Title", document.getTitle());
        assertTrue(document.isModified());
    }

    @Test
    public void testClearModified() {
        document.setTitle("Modified");
        assertTrue(document.isModified());

        document.clearModified();
        assertFalse(document.isModified());
    }

    @Test
    public void testWordCountVisitor() {
        document.addElement(new Paragraph("This is a test paragraph with five words."));
        document.addElement(new Paragraph("Another short sentence."));

        WordCountVisitor visitor = new WordCountVisitor();
        document.accept(visitor);

        // "This is a test paragraph with five words." = 8 words
        // "Another short sentence." = 3 words
        // Total = 11 words
        assertEquals(11, visitor.getTotalWords());
    }

    @Test
    public void testHTMLExportVisitor() {
        document.addElement(new Paragraph("Test paragraph"));
        
        HTMLExportVisitor visitor = new HTMLExportVisitor();
        String html = document.accept(visitor);

        assertNotNull(html);
        assertTrue(html.contains("Test Document"));
        assertTrue(html.contains("Test paragraph"));
        assertTrue(html.contains("<!DOCTYPE html>"));
        assertTrue(html.contains("<html>"));
        assertTrue(html.contains("</html>"));
    }

    @Test
    public void testMultipleElements() {
        document.addElement(new Paragraph("First paragraph"));
        document.addElement(new Paragraph("Second paragraph"));
        
        assertEquals(2, document.getElements().size());
        assertTrue(document.getElements().get(0) instanceof Paragraph);
        assertTrue(document.getElements().get(1) instanceof Paragraph);
    }

    @Test
    public void testElementCloning() throws InvalidElementException {
        Paragraph original = new Paragraph("Original text");
        Paragraph cloned = (Paragraph) original.clone();

        assertEquals(original.getText(), cloned.getText());
        assertNotEquals(original.getId(), cloned.getId());
    }

    @Test(expected = InvalidElementException.class)
    public void testInvalidHeadlineLevel() throws InvalidElementException {
        new Headline("Test", 7); // Should throw exception
    }

    @Test
    public void testHeadlineValidLevels() {
        for (int level = 1; level <= 6; level++) {
            try {
                Headline headline = new Headline("Test", level);
                assertEquals(level, headline.getLevel());
            } catch (InvalidElementException e) {
                fail("Valid level " + level + " should not throw exception");
            }
        }
    }

    @Test
    public void testImageWithoutAltText() {
        Image image = new Image("test.jpg", 100, 100);
        assertEquals("", image.getAltText());
    }

    @Test
    public void testRenderDocument() {
        document.addElement(new Paragraph("Render test"));
        
        // This should not throw an exception
        document.render();
    }

    @Test
    public void testEmptyDocumentWordCount() {
        WordCountVisitor visitor = new WordCountVisitor();
        document.accept(visitor);
        
        assertEquals(0, visitor.getTotalWords());
    }

    @Test
    public void testDocumentWithMixedElements() throws InvalidElementException {
        document.addElement(new Headline("Main Title", 1));
        document.addElement(new Paragraph("First paragraph of content."));
        document.addElement(new Image("photo.jpg", 800, 600, "A beautiful photo"));
        document.addElement(new Paragraph("Second paragraph with more text."));

        assertEquals(4, document.getElements().size());
        
        WordCountVisitor visitor = new WordCountVisitor();
        document.accept(visitor);
        
        // Headline: "Main Title" = 2 words
        // First paragraph: "First paragraph of content." = 5 words  
        // Second paragraph: "Second paragraph with more text." = 6 words
        // Total = 13 words (images don't count)
        assertEquals(13, visitor.getTotalWords());
    }
}