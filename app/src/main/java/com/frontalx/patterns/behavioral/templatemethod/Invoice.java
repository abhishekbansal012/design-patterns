package com.frontalx.patterns.behavioral.templatemethod;

import java.util.List;

public class Invoice {

    private String invoiceNumber;
    private String customerName;
    private List<InvoiceItem> items;

    public Invoice(String invoiceNumber, String customerName, List<InvoiceItem> items) {
        this.invoiceNumber = invoiceNumber;
        this.customerName = customerName;
        this.items = items;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }
}
