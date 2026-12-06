package com.frontalx.patterns.behavioral.templatemethod;

// Concrete class: the customer's copy. Each println stands in for drawing a line on a PDF page.
public class PdfInvoiceGenerator extends InvoiceGenerator {

    @Override
    protected void writeHeader(Invoice invoice) {
        System.out.println("[PDF] TAX INVOICE " + invoice.getInvoiceNumber());
        System.out.println("[PDF] Billed to: " + invoice.getCustomerName());
    }

    @Override
    protected void writeLineItem(InvoiceItem item) {
        System.out.println("[PDF] " + item.getName() + " x " + item.getQuantity()
                + " @ ₹" + item.getUnitPrice() + " = ₹" + item.getAmount());
    }

    @Override
    protected void writeTotals(double subtotal, double gst, double grandTotal) {
        System.out.println("[PDF] Subtotal: ₹" + subtotal);
        System.out.println("[PDF] GST (" + GST_PERCENT + "%): ₹" + gst);
        System.out.println("[PDF] Grand total: ₹" + grandTotal);
    }

    // Overrides the hook: the customer's copy ends with a thank-you note
    @Override
    protected void writeFooter() {
        System.out.println("[PDF] Thank you for shopping with us!");
    }
}
