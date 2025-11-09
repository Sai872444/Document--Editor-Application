package com.documenteditor.patterns.factory;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.exception.InvalidElementException;

import org.junit.Test;
import static org.junit.Assert.*;

public class DocumentElementFactoryTest {

    @Test
    public void testCreateParagraph() throws InvalidElementException {
        DocumentElement element = DocumentElementFactory.createElement("PARAGRAPH", "Test text");
        
        assertNotNull(element);
        assertTrue(element instanceof Paragraph);
        assertEquals("Test text", ((Paragraph) element).getText());
    }

    @Test
    public void testCreateHeadline() throws InvalidElementException {
        DocumentElement element = DocumentElementFactory.createElement("HEADLINE", "My Headline", "2");
        
        assertNotNull(element);
        assertTrue(element instanceof Headline);
        Headline headline = (Headline) element;
        assertEquals("My Headline", headline.getText());
        assertEquals(2, headline.getLevel());
    }

    @Test
    public void testCreateImage() throws InvalidElementException {
        DocumentElement element = DocumentElementFactory.createElement("IMAGE", "photo.jpg", "800", "600");
        
        assertNotNull(element);
        assertTrue(element instanceof Image);
        Image image = (Image) element;
        assertEquals("photo.jpg", image.getFilename());
        assertEquals(800, image.getWidth());
        assertEquals(600, image.getHeight());
    }

    @Test
    public void testCreateImageWithAltText() throws InvalidElementException {
        DocumentElement element = DocumentElementFactory.createElement("IMAGE", "photo.jpg", "800", "600", "A beautiful photo");
        
        assertNotNull(element);
        assertTrue(element instanceof Image);
        Image image = (Image) element;
        assertEquals("A beautiful photo", image.getAltText());
    }

    @Test(expected = InvalidElementException.class)
    public void testCreateParagraphMissingParams() throws InvalidElementException {
        DocumentElementFactory.createElement("PARAGRAPH"); // Missing text parameter
    }

    @Test(expected = InvalidElementException.class)
    public void testCreateHeadlineMissingParams() throws InvalidElementException {
        DocumentElementFactory.createElement("HEADLINE", "Only text"); // Missing level parameter
    }

    @Test(expected = InvalidElementException.class)
    public void testCreateImageMissingParams() throws InvalidElementException {
        DocumentElementFactory.createElement("IMAGE", "only-filename"); // Missing width and height
    }

    @Test(expected = InvalidElementException.class)
    public void testCreateHeadlineInvalidLevel() throws InvalidElementException {
        DocumentElementFactory.createElement("HEADLINE", "Test", "invalid"); // Level not a number
    }

    @Test(expected = InvalidElementException.class)
    public void testCreateImageInvalidDimensions() throws InvalidElementException {
        DocumentElementFactory.createElement("IMAGE", "test.jpg", "invalid", "600");
    }

    @Test(expected = InvalidElementException.class)
    public void testUnknownElementType() throws InvalidElementException {
        DocumentElementFactory.createElement("UNKNOWN_TYPE", "param");
    }

    @Test
    public void testCaseInsensitiveType() throws InvalidElementException {
        DocumentElement element = DocumentElementFactory.createElement("paragraph", "Test text");
        assertTrue(element instanceof Paragraph);
    }

    @Test
    public void testDirectFactoryMethods() throws InvalidElementException {
        // Test direct factory methods
        DocumentElement paragraph = DocumentElementFactory.createParagraph("Direct paragraph");
        assertTrue(paragraph instanceof Paragraph);
        
        DocumentElement headline = DocumentElementFactory.createHeadline("Direct headline", 3);
        assertTrue(headline instanceof Headline);
        
        DocumentElement image = DocumentElementFactory.createImage("direct.jpg", 100, 100);
        assertTrue(image instanceof Image);
        
        DocumentElement imageWithAlt = DocumentElementFactory.createImage("direct.jpg", 100, 100, "Alt text");
        assertTrue(imageWithAlt instanceof Image);
    }
}