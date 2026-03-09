package com.tekup.rh_management.exceptions;

public class CongeException extends RuntimeException {
    
    public CongeException(String message) {
        super(message);
    }
    
    public CongeException(String message, Throwable cause) {
        super(message, cause);
    }
}
