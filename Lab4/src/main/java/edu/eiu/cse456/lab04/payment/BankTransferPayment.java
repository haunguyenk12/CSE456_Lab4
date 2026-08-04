package edu.eiu.cse456.lab04.payment;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component("bankTransferPayment")
public class BankTransferPayment implements PaymentMethod {

    @Override
    public PaymentResult makePayment(BigDecimal amount) {
        return new PaymentResult(true, "Bank transfer of " + amount + " VND confirmed.");
    }

    @Override
    public String getMethodName() {
        return "Bank Transfer";
    }
}
