package com.documenteditor.exception;

public class FileOperationException extends DocumentEditorException {
    public FileOperationException(String message) {
        super(message, "FILE_OPERATION_ERROR");
    }
    
    public FileOperationException(String message, Throwable cause) {
        super(message, "FILE_OPERATION_ERROR", cause);
    }
}