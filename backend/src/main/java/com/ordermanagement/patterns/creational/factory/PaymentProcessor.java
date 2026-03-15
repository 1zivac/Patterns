package com.ordermanagement.patterns.creational.factory;

// PATTERN: Factory Method (Pattern 2)
public interface PaymentProcessor {
    String getType();
    boolean processPayment(double amount, String orderId);
    boolean refundPayment(String transactionId);
}
