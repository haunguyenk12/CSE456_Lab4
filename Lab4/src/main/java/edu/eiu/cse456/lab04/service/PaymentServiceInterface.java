package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Invoice;
import edu.eiu.cse456.lab04.payment.PaymentResult;

public interface PaymentServiceInterface {

    PaymentResult processPayment(Invoice invoice);
}
