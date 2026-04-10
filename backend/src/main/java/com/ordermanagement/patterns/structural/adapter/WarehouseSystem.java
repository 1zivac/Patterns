package com.ordermanagement.patterns.structural.adapter;

// PATTERN: Adapter (Pattern 6)
public interface WarehouseSystem {
    boolean checkStock(Long productId, int quantity);
    boolean reserveStock(Long productId, int quantity);
    void releaseStock(Long productId, int quantity);
}
