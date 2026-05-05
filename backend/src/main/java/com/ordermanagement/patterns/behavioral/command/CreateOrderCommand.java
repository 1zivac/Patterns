package com.ordermanagement.patterns.behavioral.command;

import com.ordermanagement.model.Order;
import com.ordermanagement.repository.OrderRepository;

// PATTERN 15: Command - creates an order and supports undo (delete)
public class CreateOrderCommand implements OrderCommand {

    private final Order order;
    private final OrderRepository repository;
    private Order savedOrder;

    public CreateOrderCommand(Order order, OrderRepository repository) {
        this.order = order;
        this.repository = repository;
    }

    @Override
    public void execute() {
        savedOrder = repository.save(order);
        System.out.println("CreateOrderCommand: order saved with id=" + savedOrder.getId());
    }

    @Override
    public void undo() {
        if (savedOrder != null) {
            repository.delete(savedOrder.getId());
            System.out.println("CreateOrderCommand undo: order deleted id=" + savedOrder.getId());
        }
    }

    @Override
    public String getCommandName() {
        return "CreateOrder";
    }

    public Order getSavedOrder() {
        return savedOrder;
    }
}
