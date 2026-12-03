package com.frontalx.patterns.behavioral.observer;

// Observer: gets notified whenever the subject's state changes
public interface OrderObserver {
    void update(String orderId, String status);
}
