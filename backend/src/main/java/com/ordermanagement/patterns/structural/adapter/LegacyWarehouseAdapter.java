package com.ordermanagement.patterns.structural.adapter;

// PATTERN: Adapter (Pattern 6) — Adapter
public class LegacyWarehouseAdapter implements WarehouseSystem {

    private final LegacyWarehouseSystem legacySystem;

    public LegacyWarehouseAdapter(LegacyWarehouseSystem legacySystem) {
        this.legacySystem = legacySystem;
    }

    @Override
    public boolean checkStock(Long productId, int quantity) {
        String itemCode = "ITEM-" + productId;
        int available = legacySystem.checkAvailability(itemCode, quantity);
        return available >= quantity;
    }

    @Override
    public boolean reserveStock(Long productId, int quantity) {
        String itemCode = "ITEM-" + productId;
        try {
            legacySystem.bookItem(itemCode, quantity);
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    @Override
    public void releaseStock(Long productId, int quantity) {
        String itemCode = "ITEM-" + productId;
        legacySystem.cancelBooking(itemCode, quantity);
    }
}
