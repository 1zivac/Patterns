package com.ordermanagement.patterns.structural.facade;

import com.ordermanagement.model.Order;
import com.ordermanagement.model.OrderItem;
import com.ordermanagement.patterns.behavioral.chain.OrderValidationChain;
import com.ordermanagement.patterns.behavioral.chain.OrderValidationRequest;
import com.ordermanagement.patterns.behavioral.command.CancelOrderCommand;
import com.ordermanagement.patterns.behavioral.command.CreateOrderCommand;
import com.ordermanagement.patterns.behavioral.command.OrderCommandInvoker;
import com.ordermanagement.patterns.behavioral.observer.OrderEventPublisher;
import com.ordermanagement.patterns.behavioral.state.*;
import com.ordermanagement.patterns.behavioral.strategy.DeliveryContext;
import com.ordermanagement.patterns.creational.builder.OrderBuilder;
import com.ordermanagement.patterns.creational.factory.PaymentProcessorFactory;
import com.ordermanagement.repository.OrderRepository;
import com.ordermanagement.repository.PaymentRepository;

import java.util.List;

// PATTERN 8: Facade — single API for create/pay/deliver pipeline
public class OrderFacade {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final OrderCommandInvoker invoker = new OrderCommandInvoker();

    public OrderFacade(OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    public Order createOrder(Long userId, List<OrderItem> items,
                             String deliveryType, String paymentType,
                             String address, boolean insurance, boolean giftWrap, String notes) {

        DeliveryContext delivery = new DeliveryContext(DeliveryContext.getStrategy(deliveryType));
        double subtotal = items.stream()
                .mapToDouble(i -> i.getUnitPrice() * i.getQuantity())
                .sum();

        Order order = OrderBuilder.newOrder()
                .withUserId(userId)
                .withDeliveryType(deliveryType)
                .withDeliveryAddress(address)
                .withDeliveryCost(delivery.calculateDeliveryCost(subtotal))
                .withInsurance(insurance)
                .withGiftWrap(giftWrap)
                .withNotes(notes)
                .addItems(items)
                .build();

        OrderValidationRequest req = new OrderValidationRequest();
        req.setOrder(order);
        req.setUserId(userId);
        req.setPaymentType(paymentType);
        OrderValidationChain.buildChain().validate(req);

        CreateOrderCommand cmd = new CreateOrderCommand(order, orderRepository);
        invoker.executeCommand(cmd);
        Order saved = cmd.getSavedOrder();

        boolean paid = PaymentProcessorFactory.create(paymentType)
                .processPayment(saved.getTotalAmount(), String.valueOf(saved.getId()));
        if (paid) {
            com.ordermanagement.model.Payment payment = new com.ordermanagement.model.Payment();
            payment.setOrderId(saved.getId());
            payment.setPaymentType(paymentType);
            payment.setAmount(saved.getTotalAmount());
            payment.setStatus("COMPLETED");
            payment.setTransactionId("TXN-" + saved.getId() + "-" + System.currentTimeMillis());
            paymentRepository.save(payment);

            orderRepository.updateStatus(saved.getId(), "PAID");
            saved.setStatus("PAID");
            OrderEventPublisher.getInstance().notifyObservers(saved.getId(), "NEW", "PAID");
        }

        return saved;
    }

    public void cancelOrder(Long orderId) {
        CancelOrderCommand cmd = new CancelOrderCommand(orderId, orderRepository);
        invoker.executeCommand(cmd);
        OrderEventPublisher.getInstance().notifyObservers(orderId, "UNKNOWN", "CANCELLED");
    }

    public String getOrderStatus(Long orderId) {
        return orderRepository.findById(orderId)
                .map(Order::getStatus)
                .orElse("NOT_FOUND");
    }

    public void advanceStatus(Long orderId, String action) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        OrderContext ctx = new OrderContext(orderId);
        ctx.setState(stateFromString(order.getStatus()));
        String oldStatus = ctx.getCurrentStateName();

        switch (action.toUpperCase()) {
            case "PAY"     -> ctx.pay();
            case "SHIP"    -> ctx.ship();
            case "DELIVER" -> ctx.deliver();
            case "CANCEL"  -> ctx.cancel();
            default        -> throw new IllegalArgumentException("Unknown action: " + action);
        }

        String newStatus = ctx.getCurrentStateName();
        orderRepository.updateStatus(orderId, newStatus);
        OrderEventPublisher.getInstance().notifyObservers(orderId, oldStatus, newStatus);
    }

    private OrderState stateFromString(String status) {
        if (status == null) return new NewOrderState();
        return switch (status.toUpperCase()) {
            case "PAID"      -> new PaidOrderState();
            case "SHIPPED"   -> new ShippedOrderState();
            case "DELIVERED" -> new DeliveredOrderState();
            case "CANCELLED" -> new CancelledOrderState();
            default          -> new NewOrderState();
        };
    }
}
