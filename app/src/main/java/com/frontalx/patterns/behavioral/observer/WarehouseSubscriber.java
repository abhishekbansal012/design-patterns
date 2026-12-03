package com.frontalx.patterns.behavioral.observer;

// An observer can react only to the updates it cares about
public class WarehouseSubscriber implements OrderObserver {
    @Override
    public void update(String orderId, String status) {
        if ("CANCELLED".equals(status)) {
            System.out.println("  Warehouse: Restocking items from order " + orderId);
        }
    }
}
