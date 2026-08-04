package edu.eiu.cse456.lab04.payment;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component("cashPayment")
public class CashPayment implements PaymentMethod {

    @Override
    public PaymentResult makePayment(BigDecimal amount) {
        return new PaymentResult(true, "Cash payment of " + amount + " VND received.");
    }

    @Override
    public String getMethodName() {
        return "Cash";
    }
}
