package com.documenteditor.patterns.adapter;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.model.elements.Paragraph;
import com.documenteditor.model.elements.Headline;
import com.documenteditor.model.elements.Image;
// Remove the unused import: import com.documenteditor.exception.InvalidElementException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DocumentAdapter {
    private JSONSerializationLibrary jsonLibrary;
    
    public DocumentAdapter() {
        this.jsonLibrary = new JSONSerializationLibrary();
    }
    
    public String serializeDocument(Document document) {
        DocumentDTO dto = new DocumentDTO(document);
        return jsonLibrary.stringify(dto);
    }
    
    public Document deserializeDocument(String json) {
        DocumentDTO dto = jsonLibrary.parse(json, DocumentDTO.class);
        return dto.toDocument();
    }
    
    // Data Transfer Object for JSON serialization
    public static class DocumentDTO {
        public String id;
        public String title;
        public List<ElementDTO> elements;
        
        public DocumentDTO(Document document) {
            this.id = document.getId();
            this.title = document.getTitle();
            this.elements = new ArrayList<>();
            
            for (DocumentElement element : document.getElements()) {
                elements.add(new ElementDTO(element));
            }
        }
        
        public DocumentDTO() {
            // Default constructor for GSON
        }
        
        public Document toDocument() {
            Document document = new Document(title);
            
            if (elements != null) {
                for (ElementDTO elementDTO : elements) {
                    try {
                        DocumentElement element = elementDTO.toElement();
                        document.addElement(element);
                    } catch (Exception e) {
                        System.err.println("Failed to load element: " + e.getMessage());
                    }
                }
            }
            
            document.clearModified();
            return document;
        }
    }
    
    public static class ElementDTO {
        public String type;
        public String id;
        public Map<String, Object> properties;
        
        public ElementDTO(DocumentElement element) {
            this.id = element.getId();
            this.type = element.getType();
            
            switch (type) {
                case "PARAGRAPH":
                    this.properties = Map.of("text", ((Paragraph) element).getText());
                    break;
                case "HEADLINE":
                    this.properties = Map.of(
                        "text", ((Headline) element).getText(),
                        "level", ((Headline) element).getLevel()
                    );
                    break;
                case "IMAGE":
                    this.properties = Map.of(
                        "filename", ((Image) element).getFilename(),
                        "width", ((Image) element).getWidth(),
                        "height", ((Image) element).getHeight(),
                        "altText", ((Image) element).getAltText()
                    );
                    break;
            }
        }
        
        public ElementDTO() {
            // Default constructor for GSON
        }
        
        public DocumentElement toElement() throws Exception {
            switch (type) {
                case "PARAGRAPH":
                    return new Paragraph((String) properties.get("text"));
                case "HEADLINE":
                    Number level = (Number) properties.get("level");
                    return new Headline(
                        (String) properties.get("text"),
                        level.intValue()
                    );
                case "IMAGE":
                    Number width = (Number) properties.get("width");
                    Number height = (Number) properties.get("height");
                    return new Image(
                        (String) properties.get("filename"),
                        width.intValue(),
                        height.intValue(),
                        (String) properties.get("altText")
                    );
                default:
                    throw new IllegalArgumentException("Unknown element type: " + type);
            }
        }
    }
}