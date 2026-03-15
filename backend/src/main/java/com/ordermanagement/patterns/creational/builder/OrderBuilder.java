package com.ordermanagement.patterns.creational.builder;

import com.ordermanagement.model.Order;
import com.ordermanagement.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

// PATTERN: Builder (Pattern 4)
public class OrderBuilder {

    private OrderBuilder() {}

    public static Builder newOrder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String deliveryType = "STANDARD";
        private String deliveryAddress;
        private double deliveryCost = 0.0;
        private String notes;
        private boolean hasInsurance = false;
        private boolean hasGiftWrap = false;
        private final List<OrderItem> items = new ArrayList<>();

        public Builder withUserId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder withDeliveryType(String deliveryType) {
            this.deliveryType = deliveryType;
            return this;
        }

        public Builder withDeliveryAddress(String deliveryAddress) {
            this.deliveryAddress = deliveryAddress;
            return this;
        }

        public Builder withDeliveryCost(double deliveryCost) {
            this.deliveryCost = deliveryCost;
            return this;
        }

        public Builder withNotes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder withInsurance(boolean hasInsurance) {
            this.hasInsurance = hasInsurance;
            return this;
        }

        public Builder withGiftWrap(boolean hasGiftWrap) {
            this.hasGiftWrap = hasGiftWrap;
            return this;
        }

        public Builder addItem(OrderItem item) {
            this.items.add(item);
            return this;
        }

        public Builder addItems(List<OrderItem> items) {
            this.items.addAll(items);
            return this;
        }

        public Order build() {
            Order order = new Order();
            order.setUserId(userId);
            order.setStatus("NEW");
            order.setDeliveryType(deliveryType);
            order.setDeliveryAddress(deliveryAddress);
            order.setDeliveryCost(deliveryCost);
            order.setNotes(notes);
            order.setHasInsurance(hasInsurance);
            order.setHasGiftWrap(hasGiftWrap);
            order.setItems(new ArrayList<>(items));

            // Calculate total: items subtotal + delivery cost
            double itemsSubtotal = items.stream()
                    .mapToDouble(item -> item.getUnitPrice() * item.getQuantity())
                    .sum();
            order.setTotalAmount(itemsSubtotal + deliveryCost);
            return order;
        }
    }
}
