package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when dynamic or custom validations violate invariants.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
