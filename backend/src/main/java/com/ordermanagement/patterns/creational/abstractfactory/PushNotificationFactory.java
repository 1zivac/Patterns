package com.ordermanagement.patterns.creational.abstractfactory;

import java.util.logging.Logger;

// PATTERN: Abstract Factory (Pattern 3) — Concrete factory
public class PushNotificationFactory extends NotificationFactory {

    @Override
    public Notification createNotification(String subject, String body, String recipient) {
        return new PushNotification(subject, body, recipient);
    }

    @Override
    public NotificationSender createSender() {
        return new PushSender();
    }

    // --- Inner classes ---

    private static class PushNotification implements Notification {
        private final String subject;
        private final String body;
        private final String recipient;

        PushNotification(String subject, String body, String recipient) {
            this.subject = subject;
            this.body = body;
            this.recipient = recipient;
        }

        @Override public String getSubject()   { return subject; }
        @Override public String getBody()      { return body; }
        @Override public String getRecipient() { return recipient; }
    }

    private static class PushSender implements NotificationSender {
        private static final Logger logger = Logger.getLogger(PushSender.class.getName());

        @Override
        public boolean send(Notification notification) {
            logger.info("Sending push notification to " + notification.getRecipient()
                    + " | Title: " + notification.getSubject());
            return true;
        }
    }
}
