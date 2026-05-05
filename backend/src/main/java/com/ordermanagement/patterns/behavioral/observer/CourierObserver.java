package com.ordermanagement.patterns.behavioral.observer;

import java.util.logging.Logger;

// PATTERN: Observer (Pattern 11) — Concrete Observer
public class CourierObserver implements OrderObserver {

    private static final Logger logger = Logger.getLogger(CourierObserver.class.getName());

    @Override
    public void onOrderStatusChanged(Long orderId, String oldStatus, String newStatus) {
        if ("PAID".equals(newStatus)) {
            logger.info("[Courier] Order " + orderId + " paid — scheduling delivery.");
        } else if ("SHIPPED".equals(newStatus)) {
            logger.info("[Courier] Order " + orderId + " shipped — updating tracking information.");
        } else {
            logger.fine("[Courier] Order " + orderId + " status changed from " + oldStatus + " to " + newStatus + " — no courier action needed.");
        }
    }
}
