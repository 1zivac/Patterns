package com.ordermanagement.patterns.creational.factory;

// PATTERN: Factory Method (Pattern 2) — Factory
public class PaymentProcessorFactory {

    private PaymentProcessorFactory() {
        // Utility class — not instantiable
    }

    /**
     * Static factory method that creates a PaymentProcessor based on the given type.
     *
     * @param type one of "STRIPE", "PAYPAL", "CASH"
     * @return the corresponding PaymentProcessor
     * @throws IllegalArgumentException if the type is unknown
     */
    public static PaymentProcessor create(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Payment type must not be null");
        }
        return switch (type.toUpperCase()) {
            case "STRIPE" -> new StripePaymentProcessor();
            case "PAYPAL" -> new PayPalPaymentProcessor();
            case "CASH"   -> new CashPaymentProcessor();
            default -> throw new IllegalArgumentException("Unknown payment type: " + type);
        };
    }
}
