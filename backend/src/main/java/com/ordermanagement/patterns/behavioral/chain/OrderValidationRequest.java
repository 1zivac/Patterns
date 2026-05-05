package com.ordermanagement.patterns.behavioral.chain;

import com.ordermanagement.model.Order;

// PATTERN: Chain of Responsibility (Pattern 14)
public class OrderValidationRequest {

    private Order order;
    private Long userId;
    private String paymentType;

    public OrderValidationRequest() {}

    public OrderValidationRequest(Order order, Long userId, String paymentType) {
        this.order = order;
        this.userId = userId;
        this.paymentType = paymentType;
    }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
}
