package com.ordermanagement.patterns.creational.abstractfactory;

// PATTERN: Abstract Factory (Pattern 3)
public abstract class NotificationFactory {

    public abstract Notification createNotification(String subject, String body, String recipient);
    public abstract NotificationSender createSender();

    /**
     * Returns the appropriate concrete factory based on the channel type.
     *
     * @param type "EMAIL", "SMS", or "PUSH"
     */
    public static NotificationFactory getInstance(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Notification type must not be null");
        }
        return switch (type.toUpperCase()) {
            case "EMAIL" -> new EmailNotificationFactory();
            case "SMS"   -> new SmsNotificationFactory();
            case "PUSH"  -> new PushNotificationFactory();
            default -> throw new IllegalArgumentException("Unknown notification type: " + type);
        };
    }
}
