package com.documenteditor.model.elements;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.patterns.visitor.DocumentVisitor;

import java.util.UUID;

public class Image implements DocumentElement {
    private String id;
    private String filename;
    private int width;
    private int height;
    private String altText;

    public Image(String filename, int width, int height) {
        this.id = UUID.randomUUID().toString();
        this.filename = filename;
        this.width = width;
        this.height = height;
        this.altText = "";
    }

    public Image(String filename, int width, int height, String altText) {
        this(filename, width, height);
        this.altText = altText;
    }

    @Override
    public String getId() { return id; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }

    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }

    public String getAltText() { return altText; }
    public void setAltText(String altText) { this.altText = altText; }

    @Override
    public void render() {
        System.out.println("Image: " + filename + " (" + width + "x" + height + ")");
        if (!altText.isEmpty()) {
            System.out.println("  Alt: " + altText);
        }
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        return new Image(this.filename, this.width, this.height, this.altText);
    }

    @Override
    public String getContent() {
        return filename;
    }

    @Override
    public String getType() {
        return "IMAGE";
    }
}