package com.documenteditor.patterns.observer;

import com.documenteditor.model.Document;

public class ModificationIndicator implements DocumentObserver {
    private boolean modified;
    
    public ModificationIndicator() {
        this.modified = false;
    }
    
    @Override
    public void update(Document document) {
        this.modified = document.isModified();
    }
    
    public boolean isModified() {
        return modified;
    }
    
    public String getStatus() {
        return modified ? "[MODIFIED]" : "[SAVED]";
    }
    
    public void clear() {
        this.modified = false;
    }
}