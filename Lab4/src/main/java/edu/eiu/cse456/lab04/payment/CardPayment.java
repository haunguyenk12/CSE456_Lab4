package edu.eiu.cse456.lab04.payment;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component("cardPayment")
public class CardPayment implements PaymentMethod {

    @Override
    public PaymentResult makePayment(BigDecimal amount) {
        return new PaymentResult(true, "Card payment of " + amount + " VND approved.");
    }

    @Override
    public String getMethodName() {
        return "Credit/Debit Card";
    }
}
