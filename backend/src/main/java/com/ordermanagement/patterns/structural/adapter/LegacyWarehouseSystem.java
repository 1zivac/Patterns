package com.ordermanagement.patterns.structural.adapter;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

// PATTERN: Adapter (Pattern 6) — Adaptee (legacy system)
public class LegacyWarehouseSystem {

    private static final Logger logger = Logger.getLogger(LegacyWarehouseSystem.class.getName());

    // Simulated in-memory stock store: itemCode -> available qty
    private final Map<String, Integer> stockStore = new HashMap<>();

    public LegacyWarehouseSystem() {
        // Seed some stock for testing
        stockStore.put("ITEM-1", 100);
        stockStore.put("ITEM-2", 50);
        stockStore.put("ITEM-3", 200);
    }

    /**
     * Old method: checks availability.
     *
     * @return available quantity (0 means not available)
     */
    public int checkAvailability(String itemCode, int qty) {
        int available = stockStore.getOrDefault(itemCode, 0);
        logger.info("[Legacy] checkAvailability(" + itemCode + ", " + qty + ") -> available=" + available);
        return available;
    }

    /**
     * Old method: books (reserves) items.
     */
    public void bookItem(String itemCode, int qty) {
        int current = stockStore.getOrDefault(itemCode, 0);
        if (current >= qty) {
            stockStore.put(itemCode, current - qty);
            logger.info("[Legacy] bookItem(" + itemCode + ", " + qty + ") -> reserved. Remaining: " + (current - qty));
        } else {
            throw new IllegalStateException("Insufficient stock for " + itemCode);
        }
    }

    /**
     * Old method: cancels a booking (returns items to stock).
     */
    public void cancelBooking(String itemCode, int qty) {
        int current = stockStore.getOrDefault(itemCode, 0);
        stockStore.put(itemCode, current + qty);
        logger.info("[Legacy] cancelBooking(" + itemCode + ", " + qty + ") -> released. New stock: " + (current + qty));
    }
}
