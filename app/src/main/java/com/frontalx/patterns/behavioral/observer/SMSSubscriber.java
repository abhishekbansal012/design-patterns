package com.frontalx.patterns.behavioral.observer;

public class SMSSubscriber implements OrderObserver {
    private final String phoneNumber;

    public SMSSubscriber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void update(String orderId, String status) {
        System.out.println("  SMS to " + phoneNumber + ": Order " + orderId + " is " + status);
    }
}
