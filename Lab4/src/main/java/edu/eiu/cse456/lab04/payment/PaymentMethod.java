package edu.eiu.cse456.lab04.payment;

import java.math.BigDecimal;

public interface PaymentMethod {

    PaymentResult makePayment(BigDecimal amount);

    String getMethodName();
}
