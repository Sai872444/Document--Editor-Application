package com.documenteditor.patterns.factory;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
import com.documenteditor.exception.InvalidElementException;

public class DocumentElementFactory {
    
    public static DocumentElement createParagraph(String text) {
        return new Paragraph(text);
    }
    
    public static DocumentElement createHeadline(String text, int level) throws InvalidElementException {
        return new Headline(text, level);
    }
    
    public static DocumentElement createImage(String filename, int width, int height) {
        return new Image(filename, width, height);
    }
    
    public static DocumentElement createImage(String filename, int width, int height, String altText) {
        return new Image(filename, width, height, altText);
    }
    
    public static DocumentElement createElement(String type, String... params) throws InvalidElementException {
        switch (type.toUpperCase()) {
            case "PARAGRAPH":
                if (params.length < 1) throw new InvalidElementException("Paragraph requires text parameter");
                return createParagraph(params[0]);
                
            case "HEADLINE":
                if (params.length < 2) throw new InvalidElementException("Headline requires text and level parameters");
                try {
                    int level = Integer.parseInt(params[1]);
                    return createHeadline(params[0], level);
                } catch (NumberFormatException e) {
                    throw new InvalidElementException("Headline level must be a number");
                }
                
            case "IMAGE":
                if (params.length < 3) throw new InvalidElementException("Image requires filename, width and height parameters");
                try {
                    int width = Integer.parseInt(params[1]);
                    int height = Integer.parseInt(params[2]);
                    if (params.length > 3) {
                        return createImage(params[0], width, height, params[3]);
                    }
                    return createImage(params[0], width, height);
                } catch (NumberFormatException e) {
                    throw new InvalidElementException("Image width and height must be numbers");
                }
                
            default:
                throw new InvalidElementException("Unknown element type: " + type);
        }
    }
}