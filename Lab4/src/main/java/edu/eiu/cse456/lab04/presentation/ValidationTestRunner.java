package edu.eiu.cse456.lab04.presentation;

import edu.eiu.cse456.lab04.entity.Product;
import edu.eiu.cse456.lab04.exception.EntityNotFoundException;
import edu.eiu.cse456.lab04.exception.InsufficientStockException;
import edu.eiu.cse456.lab04.exception.InvalidQuantityException;
import edu.eiu.cse456.lab04.service.InvoiceServiceInterface;

import java.util.LinkedHashMap;
import java.util.Map;

public class ValidationTestRunner {

    public static void runAllTests(InvoiceServiceInterface invoiceService,
                                   Long customerId,
                                   Product p1, Product p4) {

        System.out.println("\nVALIDATION TESTS");

        try {
            Map<Long, Integer> invalidQty = new LinkedHashMap<>();
            invalidQty.put(p1.getId(), 0);
            invoiceService.createInvoice(customerId, invalidQty);
            System.out.println("FAIL - Quantity = 0: no exception thrown");
        } catch (InvalidQuantityException e) {
            System.out.println("PASS - Quantity = 0: " + e.getMessage());
        }

        try {
            Map<Long, Integer> tooMuch = new LinkedHashMap<>();
            tooMuch.put(p4.getId(), 9999);
            invoiceService.createInvoice(customerId, tooMuch);
            System.out.println("FAIL - Insufficient stock: no exception thrown");
        } catch (InsufficientStockException e) {
            System.out.println("PASS - Insufficient stock: " + e.getMessage());
        }

        try {
            Map<Long, Integer> items = new LinkedHashMap<>();
            items.put(p1.getId(), 1);
            invoiceService.createInvoice(9999L, items);
            System.out.println("FAIL - Unknown customer: no exception thrown");
        } catch (EntityNotFoundException e) {
            System.out.println("PASS - Unknown customer: " + e.getMessage());
        }

        try {
            Map<Long, Integer> items = new LinkedHashMap<>();
            items.put(9999L, 1);
            invoiceService.createInvoice(customerId, items);
            System.out.println("FAIL - Unknown product: no exception thrown");
        } catch (EntityNotFoundException e) {
            System.out.println("PASS - Unknown product: " + e.getMessage());
        }
    }
}
