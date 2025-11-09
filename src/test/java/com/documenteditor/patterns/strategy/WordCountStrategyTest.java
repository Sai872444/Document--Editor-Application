package com.documenteditor.patterns.strategy;

import org.junit.Test;
import static org.junit.Assert.*;

public class WordCountStrategyTest {

    @Test
    public void testSimpleWordCountStrategy() {
        WordCountStrategy strategy = new SimpleWordCountStrategy();
        
        assertEquals(0, strategy.countWords(""));
        assertEquals(0, strategy.countWords("   "));
        assertEquals(1, strategy.countWords("Hello"));
        assertEquals(2, strategy.countWords("Hello World"));
        assertEquals(5, strategy.countWords("This is a test sentence"));
        assertEquals(4, strategy.countWords("  Multiple   spaces   here  "));
    }

    @Test
    public void testAdvancedWordCountStrategy() {
        WordCountStrategy strategy = new AdvancedWordCountStrategy();
        
        assertEquals(0, strategy.countWords(""));
        assertEquals(0, strategy.countWords("   "));
        assertEquals(1, strategy.countWords("Hello"));
        assertEquals(2, strategy.countWords("Hello World"));
        assertEquals(5, strategy.countWords("This is a test sentence"));
        assertEquals(4, strategy.countWords("  Multiple   spaces   here  "));
    }

    @Test
    public void testStrategyDescriptions() {
        WordCountStrategy simple = new SimpleWordCountStrategy();
        WordCountStrategy advanced = new AdvancedWordCountStrategy();
        
        assertEquals("Simple word count (space-separated)", simple.getDescription());
        assertEquals("Advanced word count (Unicode-aware)", advanced.getDescription());
    }

    @Test
    public void testPunctuationHandling() {
        WordCountStrategy simple = new SimpleWordCountStrategy();
        WordCountStrategy advanced = new AdvancedWordCountStrategy();
        
        String textWithPunctuation = "Hello, world! This is a test - with punctuation.";
        
        // Simple strategy counts punctuation-separated words
        assertEquals(9, simple.countWords(textWithPunctuation));
        
        // Advanced strategy should handle punctuation better
        assertEquals(8, advanced.countWords(textWithPunctuation));
    }

    @Test
    public void testUnicodeText() {
        WordCountStrategy advanced = new AdvancedWordCountStrategy();
        
        String unicodeText = "Hello 世界 Bonjour こんにちは";
        assertEquals(4, advanced.countWords(unicodeText));
    }

    @Test
    public void testNullInput() {
        WordCountStrategy simple = new SimpleWordCountStrategy();
        WordCountStrategy advanced = new AdvancedWordCountStrategy();
        
        assertEquals(0, simple.countWords(null));
        assertEquals(0, advanced.countWords(null));
    }
}