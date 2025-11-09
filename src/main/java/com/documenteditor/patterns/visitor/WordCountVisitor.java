package com.documenteditor.patterns.visitor;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.patterns.strategy.WordCountStrategy;
import com.documenteditor.patterns.strategy.SimpleWordCountStrategy;

public class WordCountVisitor implements DocumentVisitor {
    private WordCountStrategy strategy;
    private int totalWords;

    public WordCountVisitor() {
        this.strategy = new SimpleWordCountStrategy();
        this.totalWords = 0;
    }

    public WordCountVisitor(WordCountStrategy strategy) {
        this.strategy = strategy;
        this.totalWords = 0;
    }

    @Override
    public String visit(Document document) {
        totalWords = 0;
        for (var element : document.getElements()) {
            element.accept(this);
        }
        return String.valueOf(totalWords);
    }

    @Override
    public String visit(Paragraph paragraph) {
        int words = strategy.countWords(paragraph.getText());
        totalWords += words;
        return String.valueOf(words);
    }

    @Override
    public String visit(Headline headline) {
        int words = strategy.countWords(headline.getText());
        totalWords += words;
        return String.valueOf(words);
    }

    @Override
    public String visit(Image image) {
        return "0";
    }

    public int getTotalWords() {
        return totalWords;
    }
}