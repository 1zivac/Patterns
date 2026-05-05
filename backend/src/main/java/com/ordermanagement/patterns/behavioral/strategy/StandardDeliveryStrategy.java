package com.ordermanagement.patterns.behavioral.strategy;

// PATTERN: Strategy (Pattern 12) — Concrete Strategy
public class StandardDeliveryStrategy implements DeliveryStrategy {

    @Override
    public double calculateCost(double orderAmount) {
        return 200.0;
    }

    @Override
    public int getEstimatedDays() {
        return 5;
    }

    @Override
    public String getDeliveryType() {
        return "STANDARD";
    }
}
