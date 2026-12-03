package com.frontalx.patterns.behavioral.observer;

public class ObserverPatternDemo {
    public static void main(String[] args) {
        OrderTracker order = new OrderTracker("ORD-1001");

        OrderObserver email = new EmailSubscriber("customer@example.com");
        OrderObserver sms = new SMSSubscriber("+91-9000000000");
        OrderObserver warehouse = new WarehouseSubscriber();

        order.subscribe(email);
        order.subscribe(sms);
        order.subscribe(warehouse);

        order.updateStatus("SHIPPED");

        // Customer opts out of SMS; the remaining observers still get notified
        order.unsubscribe(sms);
        order.updateStatus("CANCELLED");
    }
}
