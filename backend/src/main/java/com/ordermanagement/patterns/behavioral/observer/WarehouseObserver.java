package com.ordermanagement.patterns.behavioral.observer;

import java.util.logging.Logger;

// PATTERN: Observer (Pattern 11) — Concrete Observer
public class WarehouseObserver implements OrderObserver {

    private static final Logger logger = Logger.getLogger(WarehouseObserver.class.getName());

    @Override
    public void onOrderStatusChanged(Long orderId, String oldStatus, String newStatus) {
        if ("CANCELLED".equals(newStatus)) {
            logger.info("[Warehouse] Order " + orderId + " cancelled — releasing reserved stock.");
        } else if ("PAID".equals(newStatus)) {
            logger.info("[Warehouse] Order " + orderId + " paid — confirming stock reservation.");
        } else {
            logger.fine("[Warehouse] Order " + orderId + " status changed from " + oldStatus + " to " + newStatus + " — no warehouse action needed.");
        }
    }
}
