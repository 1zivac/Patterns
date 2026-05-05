package com.ordermanagement.patterns.behavioral.observer;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// PATTERN: Observer (Pattern 11) — Subject / Event Publisher (also Singleton)
public class OrderEventPublisher {

    private static final Logger logger = Logger.getLogger(OrderEventPublisher.class.getName());
    private static volatile OrderEventPublisher instance;

    private final List<OrderObserver> observers = new ArrayList<>();

    private OrderEventPublisher() {}

    public static OrderEventPublisher getInstance() {
        if (instance == null) {
            synchronized (OrderEventPublisher.class) {
                if (instance == null) {
                    instance = new OrderEventPublisher();
                }
            }
        }
        return instance;
    }

    public synchronized void subscribe(OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            logger.info("Observer subscribed: " + observer.getClass().getSimpleName());
        }
    }

    public synchronized void unsubscribe(OrderObserver observer) {
        observers.remove(observer);
        logger.info("Observer unsubscribed: " + observer.getClass().getSimpleName());
    }

    public void notifyObservers(Long orderId, String oldStatus, String newStatus) {
        logger.info("Publishing order status change: orderId=" + orderId
                + " [" + oldStatus + " -> " + newStatus + "]");
        List<OrderObserver> snapshot;
        synchronized (this) {
            snapshot = new ArrayList<>(observers);
        }
        for (OrderObserver observer : snapshot) {
            try {
                observer.onOrderStatusChanged(orderId, oldStatus, newStatus);
            } catch (Exception e) {
                logger.warning("Observer " + observer.getClass().getSimpleName()
                        + " threw exception: " + e.getMessage());
            }
        }
    }
}
