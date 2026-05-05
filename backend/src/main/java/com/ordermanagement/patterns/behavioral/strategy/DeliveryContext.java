package com.ordermanagement.patterns.behavioral.strategy;

// PATTERN: Strategy (Pattern 12) — Context
public class DeliveryContext {

    private DeliveryStrategy strategy;

    public DeliveryContext(DeliveryStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(DeliveryStrategy strategy) {
        this.strategy = strategy;
    }

    public double calculateDeliveryCost(double orderAmount) {
        return strategy.calculateCost(orderAmount);
    }

    public int getEstimatedDays() {
        return strategy.getEstimatedDays();
    }

    public String getDeliveryType() {
        return strategy.getDeliveryType();
    }

    /**
     * Static factory method to obtain the appropriate strategy by type string.
     *
     * @param type one of "STANDARD", "EXPRESS", "PICKUP"
     */
    public static DeliveryStrategy getStrategy(String type) {
        if (type == null) return new StandardDeliveryStrategy();
        return switch (type.toUpperCase()) {
            case "EXPRESS" -> new ExpressDeliveryStrategy();
            case "PICKUP"  -> new PickupDeliveryStrategy();
            default        -> new StandardDeliveryStrategy();
        };
    }
}
