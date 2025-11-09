package com.documenteditor.patterns.observer;

public interface DocumentSubject {
    void attach(DocumentObserver observer);
    void detach(DocumentObserver observer);
    void notifyObservers();
}