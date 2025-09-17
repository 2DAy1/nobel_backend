package com.nobel.documentmanagement.exception;

public class DocumentNotFoundException extends RuntimeException {
    
    public DocumentNotFoundException(String message) {
        super(message);
    }
    
    public DocumentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static DocumentNotFoundException withId(Long id) {
        return new DocumentNotFoundException("Document with id " + id + " not found");
    }
}
