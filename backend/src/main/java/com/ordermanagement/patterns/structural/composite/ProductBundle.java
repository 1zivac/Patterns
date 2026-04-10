package com.ordermanagement.patterns.structural.composite;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// PATTERN: Composite (Pattern 9) — Composite node
public class ProductBundle implements OrderComponent {

    private static final Logger logger = Logger.getLogger(ProductBundle.class.getName());

    private final String bundleName;
    private final List<OrderComponent> children = new ArrayList<>();

    public ProductBundle(String bundleName) {
        this.bundleName = bundleName;
    }

    public void addComponent(OrderComponent component) {
        children.add(component);
    }

    public void removeComponent(OrderComponent component) {
        children.remove(component);
    }

    @Override
    public String getName() {
        return bundleName;
    }

    @Override
    public double getPrice() {
        return children.stream().mapToDouble(OrderComponent::getPrice).sum();
    }

    @Override
    public int getQuantity() {
        // A bundle counts as 1 composite unit
        return 1;
    }

    @Override
    public void display(int indent) {
        String padding = " ".repeat(indent);
        logger.info(padding + "[Bundle] " + bundleName + " total=" + getPrice());
        for (OrderComponent child : children) {
            child.display(indent + 2);
        }
    }

    public List<OrderComponent> getChildren() {
        return List.copyOf(children);
    }
}
