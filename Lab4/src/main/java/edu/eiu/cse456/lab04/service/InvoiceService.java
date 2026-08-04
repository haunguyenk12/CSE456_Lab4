package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.*;
import edu.eiu.cse456.lab04.exception.EntityNotFoundException;
import edu.eiu.cse456.lab04.exception.InsufficientStockException;
import edu.eiu.cse456.lab04.exception.InvalidQuantityException;
import edu.eiu.cse456.lab04.repository.CustomerRepository;
import edu.eiu.cse456.lab04.repository.InvoiceRepository;
import edu.eiu.cse456.lab04.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class InvoiceService implements InvoiceServiceInterface {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;

    public InvoiceService(CustomerRepository customerRepository,
                          ProductRepository productRepository,
                          InvoiceRepository invoiceRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public Invoice createInvoice(Long customerId, Map<Long, Integer> productQuantities) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer", customerId));

        Invoice invoice = new Invoice();
        invoice.setInvoiceDate(LocalDateTime.now());
        invoice.setCustomer(customer);
        invoice.setPaymentStatus(PaymentStatus.PENDING);
        invoice.setPaymentMethod("N/A");

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Long productId = entry.getKey();
            int quantity = entry.getValue();

            if (quantity <= 0) {
                throw new InvalidQuantityException(
                        "Quantity must be greater than 0 for product ID: " + productId);
            }

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new EntityNotFoundException("Product", productId));

            if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidQuantityException(
                        "Product price must be greater than 0: " + product.getName());
            }

            if (product.getStockQuantity() < quantity) {
                throw new InsufficientStockException(
                        product.getName(), product.getStockQuantity(), quantity);
            }

            BigDecimal unitPrice = product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

            InvoiceItem item = new InvoiceItem(product, quantity, unitPrice, lineTotal);
            invoice.addItem(item);

            product.setStockQuantity(product.getStockQuantity() - quantity);
            productRepository.save(product);

            totalAmount = totalAmount.add(lineTotal);
        }

        invoice.setTotalAmount(totalAmount);
        return invoiceRepository.save(invoice);
    }
}
