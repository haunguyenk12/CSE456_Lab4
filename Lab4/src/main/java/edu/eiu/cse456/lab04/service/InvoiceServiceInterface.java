package edu.eiu.cse456.lab04.service;

import edu.eiu.cse456.lab04.entity.Invoice;

import java.util.Map;

public interface InvoiceServiceInterface {

    Invoice createInvoice(Long customerId, Map<Long, Integer> productQuantities);
}
