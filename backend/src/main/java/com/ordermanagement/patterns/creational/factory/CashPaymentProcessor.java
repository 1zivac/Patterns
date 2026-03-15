package com.ordermanagement.patterns.creational.factory;

import java.util.logging.Logger;

// PATTERN: Factory Method (Pattern 2) — Concrete product
public class CashPaymentProcessor implements PaymentProcessor {

    private static final Logger logger = Logger.getLogger(CashPaymentProcessor.class.getName());

    @Override
    public String getType() {
        return "CASH";
    }

    @Override
    public boolean processPayment(double amount, String orderId) {
        logger.info("Processing cash payment of " + amount + " for order " + orderId);
        // Simulated cash payment — always succeeds (handled in-person)
        return true;
    }

    @Override
    public boolean refundPayment(String transactionId) {
        logger.info("Issuing cash refund for transaction " + transactionId);
        // Simulated cash refund
        return true;
    }
}
