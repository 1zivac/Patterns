package com.ordermanagement.patterns.creational.prototype;

import com.ordermanagement.model.Order;
import com.ordermanagement.model.OrderItem;

import java.util.ArrayList;
import java.util.List;

// PATTERN: Prototype (Pattern 5)
public class OrderTemplate implements Cloneable {

    private String deliveryType;
    private String deliveryAddress;
    private String notes;
    private boolean hasInsurance;
    private boolean hasGiftWrap;

    public OrderTemplate() {}

    public OrderTemplate(String deliveryType, String deliveryAddress, String notes,
                         boolean hasInsurance, boolean hasGiftWrap) {
        this.deliveryType = deliveryType;
        this.deliveryAddress = deliveryAddress;
        this.notes = notes;
        this.hasInsurance = hasInsurance;
        this.hasGiftWrap = hasGiftWrap;
    }

    @Override
    public OrderTemplate clone() {
        try {
            // All fields are primitives or immutable Strings, so a shallow copy is already a deep copy
            return (OrderTemplate) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Clone not supported for OrderTemplate", e);
        }
    }

    /**
     * Creates a new Order based on this template, applying the template defaults
     * and then populating userId and items.
     */
    public Order createOrder(Long userId, List<OrderItem> items) {
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus("NEW");
        order.setDeliveryType(deliveryType);
        order.setDeliveryAddress(deliveryAddress);
        order.setNotes(notes);
        order.setHasInsurance(hasInsurance);
        order.setHasGiftWrap(hasGiftWrap);

        List<OrderItem> orderItems = new ArrayList<>(items);
        order.setItems(orderItems);

        double subtotal = orderItems.stream()
                .mapToDouble(i -> i.getUnitPrice() * i.getQuantity())
                .sum();
        order.setTotalAmount(subtotal);
        return order;
    }

    // --- Getters and Setters ---

    public String getDeliveryType() { return deliveryType; }
    public void setDeliveryType(String deliveryType) { this.deliveryType = deliveryType; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isHasInsurance() { return hasInsurance; }
    public void setHasInsurance(boolean hasInsurance) { this.hasInsurance = hasInsurance; }

    public boolean isHasGiftWrap() { return hasGiftWrap; }
    public void setHasGiftWrap(boolean hasGiftWrap) { this.hasGiftWrap = hasGiftWrap; }
}
