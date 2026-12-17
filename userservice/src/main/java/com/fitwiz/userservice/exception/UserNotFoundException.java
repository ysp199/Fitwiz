package com.fitwiz.userservice.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long userId) {
        super("User not found with id: " + userId);
    }

    public UserNotFoundException(String keycloakId) {
        super("User not found for authenticated identity");
    }
}
