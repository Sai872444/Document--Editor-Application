package com.documenteditor.model.elements;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.patterns.visitor.DocumentVisitor;

import java.util.UUID;

public class Paragraph implements DocumentElement {
    private String id;
    private String text;

    public Paragraph(String text) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
    }

    @Override
    public String getId() { return id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    @Override
    public void render() {
        System.out.println("Paragraph: " + text);
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        return new Paragraph(this.text);
    }

    @Override
    public String getContent() {
        return text;
    }

    @Override
    public String getType() {
        return "PARAGRAPH";
    }
}