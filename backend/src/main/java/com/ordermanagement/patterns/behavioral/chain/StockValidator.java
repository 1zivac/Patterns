package com.ordermanagement.patterns.behavioral.chain;

import com.ordermanagement.model.OrderItem;

import java.util.List;

// PATTERN: Chain of Responsibility (Pattern 14) — Concrete Handler
public class StockValidator extends OrderValidator {

    @Override
    public void validate(OrderValidationRequest request) {
        List<OrderItem> items = request.getOrder().getItems();
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Order must contain at least one item.");
        }
        for (OrderItem item : items) {
            if (item.getQuantity() <= 0) {
                throw new ValidationException(
                        "Item quantity must be greater than 0 (productId=" + item.getProductId() + ")");
            }
            if (item.getUnitPrice() < 0) {
                throw new ValidationException(
                        "Item unit price must not be negative (productId=" + item.getProductId() + ")");
            }
        }
        handleNext(request);
    }
}
