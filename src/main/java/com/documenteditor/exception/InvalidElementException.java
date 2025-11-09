package com.documenteditor.exception;

public class InvalidElementException extends DocumentEditorException {
    public InvalidElementException(String message) {
        super(message, "INVALID_ELEMENT");
    }
    
    public InvalidElementException(String message, Throwable cause) {
        super(message, "INVALID_ELEMENT", cause);
    }
}