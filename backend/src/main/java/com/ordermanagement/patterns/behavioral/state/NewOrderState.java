package com.ordermanagement.patterns.behavioral.state;

import com.ordermanagement.patterns.behavioral.observer.OrderEventPublisher;
import java.util.logging.Logger;

// PATTERN: State (Pattern 13) — Concrete State
public class NewOrderState implements OrderState {

    private static final Logger logger = Logger.getLogger(NewOrderState.class.getName());

    @Override
    public void pay(OrderContext context) {
        logger.info("Order " + context.getOrderId() + ": NEW -> PAID");
        OrderEventPublisher.getInstance().notifyObservers(context.getOrderId(), "NEW", "PAID");
        context.setState(new PaidOrderState());
    }

    @Override
    public void ship(OrderContext context) {
        throw new IllegalStateException("Cannot ship an unpaid order (id=" + context.getOrderId() + ")");
    }

    @Override
    public void deliver(OrderContext context) {
        throw new IllegalStateException("Cannot deliver an unpaid order (id=" + context.getOrderId() + ")");
    }

    @Override
    public void cancel(OrderContext context) {
        logger.info("Order " + context.getOrderId() + ": NEW -> CANCELLED");
        OrderEventPublisher.getInstance().notifyObservers(context.getOrderId(), "NEW", "CANCELLED");
        context.setState(new CancelledOrderState());
    }

    @Override
    public String getStateName() {
        return "NEW";
    }
}
