package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when requested Role identity doesn't exist.
 */
public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException(String message) {
        super(message);
    }
}
