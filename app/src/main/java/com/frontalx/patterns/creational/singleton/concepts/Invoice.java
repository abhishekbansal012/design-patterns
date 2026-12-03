package com.frontalx.patterns.creational.singleton.concepts;

public class Invoice {

    // static final: one constant for the whole program
    public static final double GST_RATE = 0.18;

    // static: one counter shared by every Invoice.
    // Not thread-safe; see OrderCounter for why ++ needs care across threads.
    private static int issuedCount;

    // Instance fields: every Invoice gets its own copy
    private final String invoiceNumber;
    private final double amount;

    public Invoice(double amount) {
        issuedCount++;
        this.invoiceNumber = "INV-" + issuedCount;
        this.amount = amount;
    }

    // static method: called on the class, so no Invoice object is needed.
    // Writing `return amount;` here would not compile, because there is no object to read it from.
    public static int getIssuedCount() {
        return issuedCount;
    }

    // Instance method: reads this invoice's own fields plus the shared constant
    public double totalWithGst() {
        return amount * (1 + GST_RATE);
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public double getAmount() {
        return amount;
    }
}
