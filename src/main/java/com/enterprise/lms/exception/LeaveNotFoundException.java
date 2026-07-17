package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when a leave request record is not found.
 */
public class LeaveNotFoundException extends RuntimeException {
    public LeaveNotFoundException(String message) {
        super(message);
    }
}
