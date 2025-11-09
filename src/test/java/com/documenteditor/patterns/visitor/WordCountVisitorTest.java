package com.documenteditor.patterns.visitor;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.exception.InvalidElementException;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

public class WordCountVisitorTest {
    private WordCountVisitor visitor;
    private Document document;

    @Before
    public void setUp() {
        visitor = new WordCountVisitor();
        document = new Document("Test Document");
    }

    @Test
    public void testEmptyParagraph() {
        Paragraph paragraph = new Paragraph("");
        String result = paragraph.accept(visitor);
        
        assertEquals("0", result);
        assertEquals(0, visitor.getTotalWords());
    }

    @Test
    public void testSingleWordParagraph() {
        Paragraph paragraph = new Paragraph("Hello");
        String result = paragraph.accept(visitor);
        
        assertEquals("1", result);
        assertEquals(1, visitor.getTotalWords());
    }

    @Test
    public void testMultipleWordsParagraph() {
        Paragraph paragraph = new Paragraph("This is a test paragraph");
        String result = paragraph.accept(visitor);
        
        assertEquals("5", result);
        assertEquals(5, visitor.getTotalWords());
    }

    @Test
    public void testParagraphWithExtraSpaces() {
        Paragraph paragraph = new Paragraph("  Multiple   spaces   between   words  ");
        String result = paragraph.accept(visitor);
        
        assertEquals("4", result);
        assertEquals(4, visitor.getTotalWords());
    }

    @Test
    public void testHeadlineWordCount() throws InvalidElementException {
        Headline headline = new Headline("This is a headline", 1);
        String result = headline.accept(visitor);
        
        assertEquals("4", result);
        assertEquals(4, visitor.getTotalWords());
    }

    @Test
    public void testImageWordCount() {
        Image image = new Image("test.jpg", 100, 100, "Alt text for image");
        String result = image.accept(visitor);
        
        assertEquals("0", result); // Images don't contribute to word count
        assertEquals(0, visitor.getTotalWords());
    }

    @Test
    public void testDocumentWordCount() throws InvalidElementException {
        document.addElement(new Paragraph("First paragraph with words"));
        document.addElement(new Headline("Important Headline", 2));
        document.addElement(new Paragraph("Another paragraph here"));
        document.addElement(new Image("test.jpg", 100, 100));

        String result = document.accept(visitor);
        
        // Paragraph 1: 4 words
        // Headline: 2 words  
        // Paragraph 2: 3 words
        // Total: 9 words
        assertEquals("9", result);
        assertEquals(9, visitor.getTotalWords());
    }

    @Test
    public void testMixedContentDocument() throws InvalidElementException {
        document.addElement(new Headline("Welcome", 1));
        document.addElement(new Paragraph("This is the introduction."));
        document.addElement(new Paragraph("Here is some more content with additional words for counting."));
        document.addElement(new Headline("Conclusion", 2));
        document.addElement(new Paragraph("Final words."));

        document.accept(visitor);
        
        // Welcome: 1 word
        // Introduction: 4 words
        // More content: 10 words  
        // Conclusion: 1 word
        // Final words: 2 words
        // Total: 18 words
        assertEquals(18, visitor.getTotalWords());
    }

    @Test
    public void testVisitorResetOnNewDocument() throws InvalidElementException {
        // First document
        Document doc1 = new Document("Doc1");
        doc1.addElement(new Paragraph("First document text"));
        doc1.accept(visitor);
        int firstCount = visitor.getTotalWords();

        // Second document - should reset count
        Document doc2 = new Document("Doc2");
        doc2.addElement(new Paragraph("Second doc"));
        doc2.accept(visitor);
        int secondCount = visitor.getTotalWords();

        assertEquals(2, firstCount); // "First document text" = 3 words
        assertEquals(2, secondCount); // "Second doc" = 2 words
    }

    @Test
    public void testNullAndEmptyStrings() {
        Paragraph nullParagraph = new Paragraph(null);
        String result = nullParagraph.accept(visitor);
        
        assertEquals("0", result);
        assertEquals(0, visitor.getTotalWords());
    }

    @Test
    public void testPunctuationHandling() {
        Paragraph paragraph = new Paragraph("Hello, world! This is a test - with various punctuation marks.");
        String result = paragraph.accept(visitor);
        
        // Should count: Hello, world, This, is, a, test, with, various, punctuation, marks
        assertEquals("10", result);
        assertEquals(10, visitor.getTotalWords());
    }
}