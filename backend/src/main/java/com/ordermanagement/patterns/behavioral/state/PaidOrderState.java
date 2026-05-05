package com.ordermanagement.patterns.behavioral.state;

import com.ordermanagement.patterns.behavioral.observer.OrderEventPublisher;
import java.util.logging.Logger;

// PATTERN: State (Pattern 13) — Concrete State
public class PaidOrderState implements OrderState {

    private static final Logger logger = Logger.getLogger(PaidOrderState.class.getName());

    @Override
    public void pay(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " is already paid.");
    }

    @Override
    public void ship(OrderContext context) {
        logger.info("Order " + context.getOrderId() + ": PAID -> SHIPPED");
        OrderEventPublisher.getInstance().notifyObservers(context.getOrderId(), "PAID", "SHIPPED");
        context.setState(new ShippedOrderState());
    }

    @Override
    public void deliver(OrderContext context) {
        throw new IllegalStateException("Order " + context.getOrderId() + " must be shipped before delivery.");
    }

    @Override
    public void cancel(OrderContext context) {
        logger.info("Order " + context.getOrderId() + ": PAID -> CANCELLED (refund initiated)");
        OrderEventPublisher.getInstance().notifyObservers(context.getOrderId(), "PAID", "CANCELLED");
        context.setState(new CancelledOrderState());
    }

    @Override
    public String getStateName() {
        return "PAID";
    }
}
