package com.ordermanagement.patterns.behavioral.state;

// PATTERN: State (Pattern 13)
public interface OrderState {
    void pay(OrderContext context);
    void ship(OrderContext context);
    void deliver(OrderContext context);
    void cancel(OrderContext context);
    String getStateName();
}
