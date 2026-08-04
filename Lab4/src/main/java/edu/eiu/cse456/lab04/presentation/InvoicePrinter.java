package edu.eiu.cse456.lab04.presentation;

import edu.eiu.cse456.lab04.entity.Invoice;
import edu.eiu.cse456.lab04.entity.InvoiceItem;

import java.time.format.DateTimeFormatter;

public class InvoicePrinter {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void print(Invoice invoice) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("INVOICE #" + invoice.getId() + "  |  " + invoice.getInvoiceDate().format(DATE_FMT));
        System.out.println("Customer: " + invoice.getCustomer().getFullName()
                + "  |  " + invoice.getCustomer().getEmail()
                + "  |  " + invoice.getCustomer().getPhone());
        System.out.println("-".repeat(60));
        System.out.printf("%-25s %5s %12s %14s%n", "Product", "Qty", "Unit Price", "Line Total");

        for (InvoiceItem item : invoice.getItems()) {
            System.out.printf("%-25s %5d %,12.2f %,14.2f%n",
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getLineTotal());
        }

        System.out.println("-".repeat(60));
        System.out.printf("%-43s %,14.2f%n", "TOTAL", invoice.getTotalAmount());
        System.out.println(invoice.getPaymentMethod() + " - " + invoice.getPaymentStatus());
        System.out.println("=".repeat(60));
    }
}
