package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when a department record is not found.
 */
public class DepartmentNotFoundException extends RuntimeException {
    public DepartmentNotFoundException(String message) {
        super(message);
    }
}
