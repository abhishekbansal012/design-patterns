package com.frontalx.patterns.behavioral.observer;

public class EmailSubscriber implements OrderObserver {
    private final String emailAddress;

    public EmailSubscriber(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    @Override
    public void update(String orderId, String status) {
        System.out.println("  Email to " + emailAddress + ": Your order " + orderId + " is " + status);
    }
}
