package com.ordermanagement.patterns.behavioral.strategy;

// PATTERN: Strategy (Pattern 12) — Concrete Strategy
public class ExpressDeliveryStrategy implements DeliveryStrategy {

    @Override
    public double calculateCost(double orderAmount) {
        return 500.0;
    }

    @Override
    public int getEstimatedDays() {
        return 1;
    }

    @Override
    public String getDeliveryType() {
        return "EXPRESS";
    }
}
