package com.frontalx.patterns.behavioral.templatemethod;

import java.util.List;

public class TemplateMethodPatternDemo {

    public static void main(String[] args) {
        Invoice invoice = new Invoice("INV-1001", "Asha Verma", List.of(
                new InvoiceItem("Laptop", 1, 60000),
                new InvoiceItem("Wireless mouse", 2, 1500)));

        // Both generators run the same generate() steps in the same order.
        // Only the way each step is written out differs.
        System.out.println("=== PDF invoice for the customer ===");
        InvoiceGenerator pdfGenerator = new PdfInvoiceGenerator();
        pdfGenerator.generate(invoice);

        System.out.println();
        System.out.println("=== CSV invoice for the accounts team ===");
        InvoiceGenerator csvGenerator = new CsvInvoiceGenerator();
        csvGenerator.generate(invoice);
    }
}
