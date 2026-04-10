package com.ordermanagement.patterns.structural.decorator;

// PATTERN: Decorator (Pattern 7) — Concrete Decorator
public class InsuranceDecorator extends OrderPriceDecorator {

    private static final double INSURANCE_RATE = 0.02; // 2%

    public InsuranceDecorator(OrderPriceComponent wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Insurance (2%)";
    }

    @Override
    public double getCost() {
        double baseCost = wrapped.getCost();
        return baseCost + baseCost * INSURANCE_RATE;
    }
}
