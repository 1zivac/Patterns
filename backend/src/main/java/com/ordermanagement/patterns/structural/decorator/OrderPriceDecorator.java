package com.ordermanagement.patterns.structural.decorator;

// PATTERN: Decorator (Pattern 7) — Abstract Decorator
public abstract class OrderPriceDecorator implements OrderPriceComponent {

    protected final OrderPriceComponent wrapped;

    protected OrderPriceDecorator(OrderPriceComponent wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription();
    }

    @Override
    public double getCost() {
        return wrapped.getCost();
    }
}
