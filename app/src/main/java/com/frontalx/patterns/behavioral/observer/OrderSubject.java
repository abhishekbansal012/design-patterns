package com.frontalx.patterns.behavioral.observer;

// Subject: manages subscriptions and notifies every subscribed observer
public interface OrderSubject {
    void subscribe(OrderObserver observer);

    void unsubscribe(OrderObserver observer);

    void notifyObservers();
}
