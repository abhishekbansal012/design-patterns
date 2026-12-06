package com.frontalx.patterns.behavioral.templatemethod;

// Abstract class: owns the template method and the steps that every invoice format shares
public abstract class InvoiceGenerator {

    // protected so subclasses can print the rate in their labels
    protected static final int GST_PERCENT = 18;

    // Template method: fixes which steps run and in what order.
    // It is final, so no subclass can skip the GST step or reorder the invoice.
    public final void generate(Invoice invoice) {
        double subtotal = calculateSubtotal(invoice);
        double gst = subtotal * GST_PERCENT / 100;
        double grandTotal = subtotal + gst;

        writeHeader(invoice);
        for (InvoiceItem item : invoice.getItems()) {
            writeLineItem(item);
        }
        writeTotals(subtotal, gst, grandTotal);
        writeFooter();
    }

    // Shared step: written once here, so every format calculates the totals the same way
    private double calculateSubtotal(Invoice invoice) {
        double subtotal = 0;
        for (InvoiceItem item : invoice.getItems()) {
            subtotal += item.getAmount();
        }
        return subtotal;
    }

    // Primitive operations: every format must supply its own version of these steps
    protected abstract void writeHeader(Invoice invoice);

    protected abstract void writeLineItem(InvoiceItem item);

    protected abstract void writeTotals(double subtotal, double gst, double grandTotal);

    // Hook: an optional step. It does nothing unless a subclass overrides it.
    protected void writeFooter() {
    }
}
