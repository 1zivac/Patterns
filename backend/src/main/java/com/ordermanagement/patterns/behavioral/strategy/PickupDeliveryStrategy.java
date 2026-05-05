package com.ordermanagement.patterns.behavioral.strategy;

// PATTERN: Strategy (Pattern 12) — Concrete Strategy
public class PickupDeliveryStrategy implements DeliveryStrategy {

    @Override
    public double calculateCost(double orderAmount) {
        return 0.0;
    }

    @Override
    public int getEstimatedDays() {
        return 0;
    }

    @Override
    public String getDeliveryType() {
        return "PICKUP";
    }
}
