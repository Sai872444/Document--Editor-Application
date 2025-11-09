package com.documenteditor.service;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.patterns.factory.DocumentElementFactory;
import com.documenteditor.exception.InvalidElementException;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

public class DocumentServiceTest {
    private DocumentService documentService;

    @Before
    public void setUp() {
        documentService = new DocumentService();
    }

    @Test
    public void testInitialState() {
        assertNotNull(documentService.getCurrentDocument());
        assertEquals("Untitled Document", documentService.getCurrentDocument().getTitle());
        assertEquals(0, documentService.getWordCount());
        assertFalse(documentService.canUndo());
        assertFalse(documentService.canRedo());
    }

    @Test
    public void testCreateNewDocument() {
        documentService.createNewDocument("New Test Document");
        
        assertEquals("New Test Document", documentService.getCurrentDocument().getTitle());
        assertEquals(0, documentService.getWordCount());
        assertFalse(documentService.canUndo());
    }

    @Test
    public void testAddElement() throws InvalidElementException {
        DocumentElement paragraph = DocumentElementFactory.createParagraph("Test paragraph");
        documentService.addElement(paragraph);
        
        assertEquals(1, documentService.getCurrentDocument().getElements().size());
        assertTrue(documentService.canUndo());
        assertEquals(1, documentService.getWordCount());
    }

    @Test
    public void testUndoRedo() throws InvalidElementException {
        DocumentElement paragraph = DocumentElementFactory.createParagraph("Test paragraph");
        documentService.addElement(paragraph);
        
        assertEquals(1, documentService.getCurrentDocument().getElements().size());
        
        // Test undo
        boolean undone = documentService.undo();
        assertTrue(undone);
        assertEquals(0, documentService.getCurrentDocument().getElements().size());
        assertTrue(documentService.canRedo());
        
        // Test redo
        boolean redone = documentService.redo();
        assertTrue(redone);
        assertEquals(1, documentService.getCurrentDocument().getElements().size());
    }

    @Test
    public void testWordCountWithMultipleElements() throws InvalidElementException {
        documentService.addElement(DocumentElementFactory.createParagraph("First paragraph with words"));
        documentService.addElement(DocumentElementFactory.createParagraph("Second paragraph here"));
        documentService.addElement(DocumentElementFactory.createHeadline("Important Title", 1));
        
        // First: 4 words, Second: 3 words, Title: 2 words = 9 total
        assertEquals(9, documentService.getWordCount());
    }

    @Test
    public void testExportToHTML() throws InvalidElementException {
        documentService.addElement(DocumentElementFactory.createParagraph("Test content"));
        
        String html = documentService.exportToHTML();
        
        assertNotNull(html);
        assertTrue(html.contains("<!DOCTYPE html>"));
        assertTrue(html.contains("Test content"));
        assertTrue(html.contains("<html>"));
        assertTrue(html.contains("</html>"));
    }

    @Test
    public void testRenderDocument() throws InvalidElementException {
        documentService.addElement(DocumentElementFactory.createParagraph("Render test"));
        
        // Should not throw an exception
        documentService.renderDocument();
    }

    @Test
    public void testMultipleOperationsUndoRedo() throws InvalidElementException {
        // Add multiple elements
        documentService.addElement(DocumentElementFactory.createParagraph("First"));
        documentService.addElement(DocumentElementFactory.createParagraph("Second"));
        documentService.addElement(DocumentElementFactory.createParagraph("Third"));
        
        assertEquals(3, documentService.getCurrentDocument().getElements().size());
        
        // Undo all additions
        documentService.undo();
        documentService.undo();
        documentService.undo();
        
        assertEquals(0, documentService.getCurrentDocument().getElements().size());
        
        // Redo all
        documentService.redo();
        documentService.redo();
        documentService.redo();
        
        assertEquals(3, documentService.getCurrentDocument().getElements().size());
    }
}