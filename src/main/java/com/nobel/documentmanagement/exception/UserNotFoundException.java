package com.nobel.documentmanagement.exception;

public class UserNotFoundException extends RuntimeException {
    
    public UserNotFoundException(String message) {
        super(message);
    }
    
    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static UserNotFoundException withLogin(String login) {
        return new UserNotFoundException("User with login " + login + " not found");
    }
}
