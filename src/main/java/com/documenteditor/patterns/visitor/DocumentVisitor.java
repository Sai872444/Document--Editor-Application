package com.documenteditor.patterns.visitor;

import com.documenteditor.model.Document;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;

public interface DocumentVisitor {
    String visit(Document document);
    String visit(Paragraph paragraph);
    String visit(Headline headline);
    String visit(Image image);
}