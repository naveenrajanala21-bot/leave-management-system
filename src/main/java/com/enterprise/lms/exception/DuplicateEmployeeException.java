package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when email unique constraint check fails.
 */
public class DuplicateEmployeeException extends RuntimeException {
    public DuplicateEmployeeException(String message) {
        super(message);
    }
}
