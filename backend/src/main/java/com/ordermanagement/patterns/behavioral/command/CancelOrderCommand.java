package com.ordermanagement.patterns.behavioral.command;

import com.ordermanagement.repository.OrderRepository;

// PATTERN 15: Command - cancels an order and supports undo (restore previous status)
public class CancelOrderCommand implements OrderCommand {

    private final Long orderId;
    private final OrderRepository repository;
    private String previousStatus;

    public CancelOrderCommand(Long orderId, OrderRepository repository) {
        this.orderId = orderId;
        this.repository = repository;
    }

    @Override
    public void execute() {
        repository.findById(orderId).ifPresent(order -> {
            previousStatus = order.getStatus();
            repository.updateStatus(orderId, "CANCELLED");
            System.out.println("CancelOrderCommand: order " + orderId + " cancelled (was " + previousStatus + ")");
        });
    }

    @Override
    public void undo() {
        if (previousStatus != null) {
            repository.updateStatus(orderId, previousStatus);
            System.out.println("CancelOrderCommand undo: order " + orderId + " restored to " + previousStatus);
        }
    }

    @Override
    public String getCommandName() {
        return "CancelOrder#" + orderId;
    }
}
