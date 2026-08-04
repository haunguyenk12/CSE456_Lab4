package edu.eiu.cse456.lab04.presentation;

import edu.eiu.cse456.lab04.config.AppConfig;
import edu.eiu.cse456.lab04.entity.*;
import edu.eiu.cse456.lab04.payment.PaymentResult;
import edu.eiu.cse456.lab04.service.CustomerService;
import edu.eiu.cse456.lab04.service.InvoiceServiceInterface;
import edu.eiu.cse456.lab04.service.PaymentServiceInterface;
import edu.eiu.cse456.lab04.service.ProductService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger HIBERNATE_LOG = Logger.getLogger("org.hibernate");

    public static void main(String[] args) {
        HIBERNATE_LOG.setLevel(Level.WARNING);

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            CustomerService customerService = context.getBean(CustomerService.class);
            ProductService productService = context.getBean(ProductService.class);
            InvoiceServiceInterface invoiceService = context.getBean(InvoiceServiceInterface.class);
            PaymentServiceInterface paymentService = context.getBean(PaymentServiceInterface.class);

            Customer customer = customerService.createCustomer(
                    "Nguyen Van An", "an@example.com", "0901234567");

            Product p1 = productService.createProduct("Mechanical Keyboard", new BigDecimal("850000"), 50);
            productService.createProduct("Wireless Mouse", new BigDecimal("450000"), 100);
            Product p3 = productService.createProduct("USB-C Hub", new BigDecimal("620000"), 30);
            Product p4 = productService.createProduct("Monitor Stand", new BigDecimal("350000"), 25);
            Product p5 = productService.createProduct("Webcam HD", new BigDecimal("780000"), 40);

            System.out.println("Customer #" + customer.getId() + " and 5 products created.");

            Map<Long, Integer> orderItems = new LinkedHashMap<>();
            orderItems.put(p1.getId(), 2);
            orderItems.put(p3.getId(), 1);
            orderItems.put(p5.getId(), 3);

            Invoice invoice = invoiceService.createInvoice(customer.getId(), orderItems);

            PaymentResult result = paymentService.processPayment(invoice);
            System.out.println("Payment: " + result.getMessage());

            InvoicePrinter.print(invoice);

            ValidationTestRunner.runAllTests(invoiceService, customer.getId(), p1, p4);

        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
        }
    }
}
