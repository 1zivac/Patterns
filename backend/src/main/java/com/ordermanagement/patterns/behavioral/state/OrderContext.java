package com.ordermanagement.patterns.behavioral.state;

// PATTERN: State (Pattern 13) — Context
public class OrderContext {

    private OrderState currentState;
    private final Long orderId;

    public OrderContext(Long orderId) {
        this.orderId = orderId;
        this.currentState = new NewOrderState();
    }

    public void setState(OrderState state) {
        this.currentState = state;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getCurrentStateName() {
        return currentState.getStateName();
    }

    public void pay() {
        currentState.pay(this);
    }

    public void ship() {
        currentState.ship(this);
    }

    public void deliver() {
        currentState.deliver(this);
    }

    public void cancel() {
        currentState.cancel(this);
    }
}
