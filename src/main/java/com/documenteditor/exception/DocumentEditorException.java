package com.documenteditor.exception;

public class DocumentEditorException extends Exception {
    private String errorCode;
    
    public DocumentEditorException(String message) {
        super(message);
    }
    
    public DocumentEditorException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public DocumentEditorException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public DocumentEditorException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}