package com.ordermanagement.patterns.structural.composite;

import java.util.logging.Logger;

// PATTERN: Composite (Pattern 9) — Leaf node
public class SingleProduct implements OrderComponent {

    private static final Logger logger = Logger.getLogger(SingleProduct.class.getName());

    private final String name;
    private final double price;
    private final int quantity;

    public SingleProduct(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    @Override
    public String getName() { return name; }

    @Override
    public double getPrice() { return price * quantity; }

    @Override
    public int getQuantity() { return quantity; }

    @Override
    public void display(int indent) {
        String padding = " ".repeat(indent);
        logger.info(padding + "- " + name + " x" + quantity + " @ " + price + " each = " + getPrice());
    }
}
