package com.ordermanagement.patterns.creational.factory;

import java.util.logging.Logger;

// PATTERN: Factory Method (Pattern 2) — Concrete product
public class PayPalPaymentProcessor implements PaymentProcessor {

    private static final Logger logger = Logger.getLogger(PayPalPaymentProcessor.class.getName());

    @Override
    public String getType() {
        return "PAYPAL";
    }

    @Override
    public boolean processPayment(double amount, String orderId) {
        logger.info("Processing PayPal payment of " + amount + " for order " + orderId);
        // Simulated successful PayPal payment
        return true;
    }

    @Override
    public boolean refundPayment(String transactionId) {
        logger.info("Refunding via PayPal for transaction " + transactionId);
        // Simulated successful PayPal refund
        return true;
    }
}
