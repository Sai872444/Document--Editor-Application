package com.documenteditor.model;

import com.documenteditor.patterns.visitor.DocumentVisitor;
import com.documenteditor.patterns.observer.DocumentSubject;
import com.documenteditor.patterns.observer.DocumentObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Document implements DocumentSubject {
    private String id;
    private String title;
    private List<DocumentElement> elements;
    private List<DocumentObserver> observers;
    private boolean modified;

    public Document() {
        this.id = UUID.randomUUID().toString();
        this.title = "Untitled Document";
        this.elements = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.modified = false;
    }

    public Document(String title) {
        this();
        this.title = title;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { 
        this.title = title; 
        setModified(true);
    }

    public void addElement(DocumentElement element) {
        elements.add(element);
        setModified(true);
    }

    public void removeElement(String elementId) {
        elements.removeIf(element -> element.getId().equals(elementId));
        setModified(true);
    }

    public List<DocumentElement> getElements() {
        return new ArrayList<>(elements);
    }

    public void render() {
        System.out.println("\n=== " + title + " ===");
        for (DocumentElement element : elements) {
            element.render();
        }
        System.out.println("=====================");
    }

    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean modified) {
        this.modified = modified;
        if (modified) {
            notifyObservers();
        }
    }

    public void clearModified() {
        this.modified = false;
    }

    // Observer pattern implementation
    @Override
    public void attach(DocumentObserver observer) {
        observers.add(observer);
    }

    @Override
    public void detach(DocumentObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (DocumentObserver observer : observers) {
            observer.update(this);
        }
    }
}