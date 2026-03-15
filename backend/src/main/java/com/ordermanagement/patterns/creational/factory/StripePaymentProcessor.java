package com.ordermanagement.patterns.creational.factory;

import java.util.logging.Logger;

// PATTERN: Factory Method (Pattern 2) — Concrete product
public class StripePaymentProcessor implements PaymentProcessor {

    private static final Logger logger = Logger.getLogger(StripePaymentProcessor.class.getName());

    @Override
    public String getType() {
        return "STRIPE";
    }

    @Override
    public boolean processPayment(double amount, String orderId) {
        logger.info("Processing Stripe payment of " + amount + " for order " + orderId);
        // Simulated successful Stripe payment
        return true;
    }

    @Override
    public boolean refundPayment(String transactionId) {
        logger.info("Refunding via Stripe for transaction " + transactionId);
        // Simulated successful Stripe refund
        return true;
    }
}
