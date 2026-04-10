package com.ordermanagement.patterns.structural.decorator;

// PATTERN: Decorator (Pattern 7) — Concrete Decorator
public class GiftWrapDecorator extends OrderPriceDecorator {

    private static final double GIFT_WRAP_COST = 150.0;

    public GiftWrapDecorator(OrderPriceComponent wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Gift Wrap";
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + GIFT_WRAP_COST;
    }
}
