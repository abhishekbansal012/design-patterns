package com.frontalx.patterns.creational.singleton.concepts;

public class StaticDemo {
    public static void main(String[] args) {
        // A static method works before any object exists, just like Singleton.getInstance()
        System.out.println("Invoices issued before creating any: " + Invoice.getIssuedCount());
        System.out.println();

        Invoice laptop = new Invoice(50000);
        Invoice phone = new Invoice(20000);
        Invoice charger = new Invoice(1500);

        // Instance fields: each invoice keeps its own number and amount
        for (Invoice invoice : new Invoice[] {laptop, phone, charger}) {
            System.out.printf("%s: ₹%.2f + %.0f%% GST = ₹%.2f%n",
                    invoice.getInvoiceNumber(),
                    invoice.getAmount(),
                    Invoice.GST_RATE * 100,
                    invoice.totalWithGst());
        }
        System.out.println();

        // Static field: one counter shared by all three invoices
        System.out.println("Invoices issued after creating three: " + Invoice.getIssuedCount());
    }
}
