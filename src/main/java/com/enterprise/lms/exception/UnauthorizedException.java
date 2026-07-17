package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when token verify or access rights fail.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
