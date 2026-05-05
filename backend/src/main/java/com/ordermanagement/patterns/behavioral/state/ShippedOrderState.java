package com.ordermanagement.patterns.behavioral.state;

import com.ordermanagement.patterns.behavioral.observer.OrderEventPublisher;
import java.util.logging.Logger;

// PATTERN: State (Pattern 13) — Concrete State
public class ShippedOrderState implements OrderState {

    private static final Logger logger = Logger.getLogger(ShippedOrderState.class.getName());

    @Override
    public void pay(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already paid and shipped.");
    }

    @Override
    public void ship(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already shipped.");
    }

    @Override
    public void deliver(OrderContext context) {
        logger.info("Order " + context.getOrderId() + ": SHIPPED -> DELIVERED");
        OrderEventPublisher.getInstance().notifyObservers(context.getOrderId(), "SHIPPED", "DELIVERED");
        context.setState(new DeliveredOrderState());
    }

    @Override
    public void cancel(OrderContext context) {
        throw new IllegalStateException("Cannot cancel shipped order (id=" + context.getOrderId() + "). Contact support.");
    }

    @Override
    public String getStateName() {
        return "SHIPPED";
    }
}
