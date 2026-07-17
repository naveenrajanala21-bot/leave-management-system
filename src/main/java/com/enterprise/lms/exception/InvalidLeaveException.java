package com.enterprise.lms.exception;

/**
 * Custom runtime exception thrown when leave properties (dates, balances, rules) are violated.
 */
public class InvalidLeaveException extends RuntimeException {
    public InvalidLeaveException(String message) {
        super(message);
    }
}
