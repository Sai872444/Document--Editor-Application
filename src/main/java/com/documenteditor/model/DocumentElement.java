package com.documenteditor.model;

import com.documenteditor.patterns.visitor.DocumentVisitor;

public interface DocumentElement {
    String getId();
    void render();
    String accept(DocumentVisitor visitor);
    DocumentElement clone();
    String getContent();
    String getType();
}