package com.ordermanagement.patterns.creational.abstractfactory;

import java.util.logging.Logger;

// PATTERN: Abstract Factory (Pattern 3) — Concrete factory
public class EmailNotificationFactory extends NotificationFactory {

    @Override
    public Notification createNotification(String subject, String body, String recipient) {
        return new EmailNotification(subject, body, recipient);
    }

    @Override
    public NotificationSender createSender() {
        return new EmailSender();
    }

    // --- Inner classes ---

    private static class EmailNotification implements Notification {
        private final String subject;
        private final String body;
        private final String recipient;

        EmailNotification(String subject, String body, String recipient) {
            this.subject = subject;
            this.body = body;
            this.recipient = recipient;
        }

        @Override public String getSubject()   { return subject; }
        @Override public String getBody()      { return body; }
        @Override public String getRecipient() { return recipient; }
    }

    private static class EmailSender implements NotificationSender {
        private static final Logger logger = Logger.getLogger(EmailSender.class.getName());

        @Override
        public boolean send(Notification notification) {
            logger.info("Sending email to " + notification.getRecipient()
                    + " | Subject: " + notification.getSubject());
            return true;
        }
    }
}
