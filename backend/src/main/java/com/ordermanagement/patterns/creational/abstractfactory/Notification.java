package com.ordermanagement.patterns.creational.abstractfactory;

// PATTERN: Abstract Factory (Pattern 3)
public interface Notification {
    String getSubject();
    String getBody();
    String getRecipient();
}
