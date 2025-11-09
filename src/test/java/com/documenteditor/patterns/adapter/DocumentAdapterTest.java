package com.documenteditor.patterns.adapter;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.exception.InvalidElementException;

import org.junit.Test;
import static org.junit.Assert.*;

public class DocumentAdapterTest {
    private DocumentAdapter adapter = new DocumentAdapter();

    @Test
    public void testSerializeDeserializeEmptyDocument() {
        Document original = new Document("Test Document");
        
        String json = adapter.serializeDocument(original);
        Document restored = adapter.deserializeDocument(json);
        
        assertNotNull(json);
        assertNotNull(restored);
        assertEquals(original.getTitle(), restored.getTitle());
        assertEquals(0, restored.getElements().size());
    }

    @Test
    public void testSerializeDeserializeWithElements() throws InvalidElementException {
        Document original = new Document("Test Document");
        original.addElement(new Paragraph("Test paragraph"));
        original.addElement(new Headline("Test Headline", 2));
        original.addElement(new Image("test.jpg", 800, 600, "Test image"));
        
        String json = adapter.serializeDocument(original);
        Document restored = adapter.deserializeDocument(json);
        
        assertNotNull(restored);
        assertEquals(original.getTitle(), restored.getTitle());
        assertEquals(3, restored.getElements().size());
        
        // Check that elements are properly restored
        assertEquals("Test paragraph", restored.getElements().get(0).getContent());
        assertEquals("Test Headline", restored.getElements().get(1).getContent());
        assertEquals("test.jpg", restored.getElements().get(2).getContent());
    }

    @Test
    public void testJSONStructure() throws InvalidElementException {
        Document document = new Document("JSON Test");
        document.addElement(new Paragraph("Simple text"));
        
        String json = adapter.serializeDocument(document);
        
        assertTrue(json.contains("\"title\""));
        assertTrue(json.contains("\"elements\""));
        assertTrue(json.contains("\"type\""));
        assertTrue(json.contains("\"PARAGRAPH\""));
        assertTrue(json.contains("\"properties\""));
    }

    @Test
    public void testRoundTripConsistency() throws InvalidElementException {
        Document original = new Document("Round Trip Test");
        original.addElement(new Paragraph("First element"));
        original.addElement(new Headline("Main Title", 1));
        
        String json1 = adapter.serializeDocument(original);
        Document intermediate = adapter.deserializeDocument(json1);
        String json2 = adapter.serializeDocument(intermediate);
        
        // The JSON should be equivalent after round trip
        assertEquals(json1, json2);
    }

    @Test
    public void testMalformedJSON() {
        try {
            adapter.deserializeDocument("invalid json {");
            fail("Should have thrown exception for invalid JSON");
        } catch (Exception e) {
            // Expected behavior
        }
    }

    @Test
    public void testNullDocument() {
        try {
            adapter.serializeDocument(null);
            fail("Should have handled null document");
        } catch (Exception e) {
            // Expected behavior
        }
    }
}