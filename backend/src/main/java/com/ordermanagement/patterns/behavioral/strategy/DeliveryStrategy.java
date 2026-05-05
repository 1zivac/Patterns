package com.ordermanagement.patterns.behavioral.strategy;

// PATTERN: Strategy (Pattern 12)
public interface DeliveryStrategy {
    double calculateCost(double orderAmount);
    int getEstimatedDays();
    String getDeliveryType();
}
