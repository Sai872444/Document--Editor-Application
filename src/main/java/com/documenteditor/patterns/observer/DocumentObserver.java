package com.documenteditor.patterns.observer;

import com.documenteditor.model.Document;

public interface DocumentObserver {
    void update(Document document);
}