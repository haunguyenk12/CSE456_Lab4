package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Invoice;
import edu.eiu.cse456.lab04.entity.PaymentStatus;
import edu.eiu.cse456.lab04.payment.PaymentMethod;
import edu.eiu.cse456.lab04.payment.PaymentResult;
import edu.eiu.cse456.lab04.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentService implements PaymentServiceInterface {

    private final PaymentMethod paymentMethod;
    private final InvoiceRepository invoiceRepository;

    public PaymentService(PaymentMethod paymentMethod, InvoiceRepository invoiceRepository) {
        this.paymentMethod = paymentMethod;
        this.invoiceRepository = invoiceRepository;
    }

    @Override
    public PaymentResult processPayment(Invoice invoice) {
        PaymentResult result = paymentMethod.makePayment(invoice.getTotalAmount());

        invoice.setPaymentMethod(paymentMethod.getMethodName());

        if (result.isSuccess()) {
            invoice.setPaymentStatus(PaymentStatus.PAID);
        } else {
            invoice.setPaymentStatus(PaymentStatus.FAILED);
        }

        invoiceRepository.save(invoice);

        return result;
    }
}
