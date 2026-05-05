package com.ordermanagement.patterns.behavioral.observer;

import com.ordermanagement.patterns.creational.abstractfactory.Notification;
import com.ordermanagement.patterns.creational.abstractfactory.NotificationFactory;
import com.ordermanagement.patterns.creational.abstractfactory.NotificationSender;

import java.util.logging.Logger;

// PATTERN: Observer (Pattern 11) — Concrete Observer
public class CustomerObserver implements OrderObserver {

    private static final Logger logger = Logger.getLogger(CustomerObserver.class.getName());

    @Override
    public void onOrderStatusChanged(Long orderId, String oldStatus, String newStatus) {
        logger.info("[Customer] Sending notification for order " + orderId
                + " status change: " + oldStatus + " -> " + newStatus);
        try {
            NotificationFactory factory = NotificationFactory.getInstance("EMAIL");
            NotificationSender sender = factory.createSender();
            Notification notification = factory.createNotification(
                    "Order #" + orderId + " status updated",
                    "Your order status changed from " + oldStatus + " to " + newStatus + ".",
                    "customer@example.com"
            );
            sender.send(notification);
        } catch (Exception e) {
            logger.warning("[Customer] Failed to send notification: " + e.getMessage());
        }
    }
}
