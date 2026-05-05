package com.ordermanagement.patterns.behavioral.state;

// PATTERN: State (Pattern 13) — Concrete State
public class CancelledOrderState implements OrderState {

    @Override
    public void pay(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is cancelled and cannot be paid.");
    }

    @Override
    public void ship(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is cancelled and cannot be shipped.");
    }

    @Override
    public void deliver(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is cancelled and cannot be delivered.");
    }

    @Override
    public void cancel(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already cancelled.");
    }

    @Override
    public String getStateName() {
        return "CANCELLED";
    }
}
