package com.documenteditor.model.elements;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.patterns.visitor.DocumentVisitor;
import com.documenteditor.exception.InvalidElementException;

import java.util.UUID;

public class Headline implements DocumentElement {
    private String id;
    private String text;
    private int level;

    public Headline(String text, int level) throws InvalidElementException {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        setLevel(level);
    }

    @Override
    public String getId() { return id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getLevel() { return level; }
    
    public void setLevel(int level) throws InvalidElementException {
        if (level < 1 || level > 6) {
            throw new InvalidElementException("Headline level must be between 1 and 6");
        }
        this.level = level;
    }

    @Override
    public void render() {
        String prefix = "=".repeat(level);
        System.out.println(prefix + " Headline " + prefix + ": " + text);
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        try {
            return new Headline(this.text, this.level);
        } catch (InvalidElementException e) {
            throw new RuntimeException("Cloning failed", e);
        }
    }

    @Override
    public String getContent() {
        return text;
    }

    @Override
    public String getType() {
        return "HEADLINE";
    }
}