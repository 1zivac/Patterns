package com.ordermanagement.patterns.creational.abstractfactory;

import java.util.logging.Logger;

// PATTERN: Abstract Factory (Pattern 3) — Concrete factory
public class SmsNotificationFactory extends NotificationFactory {

    @Override
    public Notification createNotification(String subject, String body, String recipient) {
        return new SmsNotification(subject, body, recipient);
    }

    @Override
    public NotificationSender createSender() {
        return new SmsSender();
    }

    // --- Inner classes ---

    private static class SmsNotification implements Notification {
        private final String subject;
        private final String body;
        private final String recipient;

        SmsNotification(String subject, String body, String recipient) {
            this.subject = subject;
            this.body = body;
            this.recipient = recipient;
        }

        @Override public String getSubject()   { return subject; }
        @Override public String getBody()      { return body; }
        @Override public String getRecipient() { return recipient; }
    }

    private static class SmsSender implements NotificationSender {
        private static final Logger logger = Logger.getLogger(SmsSender.class.getName());

        @Override
        public boolean send(Notification notification) {
            logger.info("Sending SMS to " + notification.getRecipient()
                    + " | Message: " + notification.getBody());
            return true;
        }
    }
}
