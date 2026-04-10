package com.ordermanagement.patterns.structural.decorator;

import com.ordermanagement.model.Order;

// PATTERN: Decorator (Pattern 7) — Concrete Component
public class BaseOrderPrice implements OrderPriceComponent {

    private final Order order;

    public BaseOrderPrice(Order order) {
        this.order = order;
    }

    @Override
    public String getDescription() {
        return "Order items";
    }

    @Override
    public double getCost() {
        // Sum of all item subtotals (quantity * unitPrice)
        return order.getItems().stream()
                .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                .sum();
    }
}
