package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when an employee record is not found.
 */
public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
