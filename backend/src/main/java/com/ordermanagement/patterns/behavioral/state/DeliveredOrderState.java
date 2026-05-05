package com.ordermanagement.patterns.behavioral.state;

// PATTERN: State (Pattern 13) — Concrete State
public class DeliveredOrderState implements OrderState {

    @Override
    public void pay(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already delivered.");
    }

    @Override
    public void ship(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already delivered.");
    }

    @Override
    public void deliver(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already delivered.");
    }

    @Override
    public void cancel(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already delivered and cannot be cancelled.");
    }

    @Override
    public String getStateName() {
        return "DELIVERED";
    }
}
