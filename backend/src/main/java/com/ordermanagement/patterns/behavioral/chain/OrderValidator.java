package com.ordermanagement.patterns.behavioral.chain;

// PATTERN: Chain of Responsibility (Pattern 14) — Abstract Handler
public abstract class OrderValidator {

    private OrderValidator next;

    public OrderValidator setNext(OrderValidator next) {
        this.next = next;
        return next;
    }

    public abstract void validate(OrderValidationRequest request);

    protected void handleNext(OrderValidationRequest request) {
        if (next != null) {
            next.validate(request);
        }
    }
}
