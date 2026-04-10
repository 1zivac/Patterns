package com.ordermanagement.patterns.structural.composite;

// PATTERN: Composite (Pattern 9)
public interface OrderComponent {
    String getName();
    double getPrice();
    int getQuantity();
    void display(int indent);
}
