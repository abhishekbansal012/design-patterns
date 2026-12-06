package com.frontalx.patterns.behavioral.templatemethod;

public class InvoiceItem {

    private String name;
    private int quantity;
    private double unitPrice;

    public InvoiceItem(String name, int quantity, double unitPrice) {
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getAmount() {
        return quantity * unitPrice;
    }
}
