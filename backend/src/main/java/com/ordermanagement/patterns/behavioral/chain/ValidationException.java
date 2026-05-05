package com.ordermanagement.patterns.behavioral.chain;

// PATTERN: Chain of Responsibility (Pattern 14) — Exception
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
