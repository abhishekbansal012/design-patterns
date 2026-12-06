package com.frontalx.patterns.behavioral.templatemethod;

// Concrete class: the accounts team's copy, as CSV rows for their accounting software.
// It doesn't override writeFooter(), so the hook's default applies and the file has no footer.
public class CsvInvoiceGenerator extends InvoiceGenerator {

    @Override
    protected void writeHeader(Invoice invoice) {
        System.out.println("invoice_number," + invoice.getInvoiceNumber());
        System.out.println("customer," + invoice.getCustomerName());
        System.out.println("item,quantity,unit_price,amount");
    }

    @Override
    protected void writeLineItem(InvoiceItem item) {
        System.out.println(item.getName() + "," + item.getQuantity() + ","
                + item.getUnitPrice() + "," + item.getAmount());
    }

    @Override
    protected void writeTotals(double subtotal, double gst, double grandTotal) {
        System.out.println("subtotal,,," + subtotal);
        System.out.println("gst_" + GST_PERCENT + "_percent,,," + gst);
        System.out.println("grand_total,,," + grandTotal);
    }
}
