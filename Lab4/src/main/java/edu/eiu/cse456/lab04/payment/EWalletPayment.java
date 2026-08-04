package edu.eiu.cse456.lab04.payment;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component("eWalletPayment")
public class EWalletPayment implements PaymentMethod {

    @Override
    public PaymentResult makePayment(BigDecimal amount) {
        return new PaymentResult(true, "E-Wallet payment of " + amount + " VND approved.");
    }

    @Override
    public String getMethodName() {
        return "E-Wallet";
    }
}
