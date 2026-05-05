package com.ordermanagement.patterns.behavioral.observer;

// PATTERN: Observer (Pattern 11)
public interface OrderObserver {
    void onOrderStatusChanged(Long orderId, String oldStatus, String newStatus);
}
