package com.frontalx.patterns.behavioral.observer;

import java.util.ArrayList;
import java.util.List;

// Concrete subject: holds the order status and pushes every change to its observers
public class OrderTracker implements OrderSubject {
    private final String orderId;
    private String status;
    private final List<OrderObserver> observers = new ArrayList<>();

    public OrderTracker(String orderId) {
        this.orderId = orderId;
        this.status = "PLACED";
    }

    @Override
    public void subscribe(OrderObserver observer) {
        observers.add(observer);
    }

    @Override
    public void unsubscribe(OrderObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (OrderObserver observer : observers) {
            observer.update(orderId, status);
        }
    }

    public void updateStatus(String status) {
        this.status = status;
        System.out.println("Order " + orderId + " status changed to " + status);
        notifyObservers(); // The tracker does not know what each observer does with the update
    }
}
