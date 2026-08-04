package edu.eiu.cse456.lab04.config;

import edu.eiu.cse456.lab04.payment.CardPayment;
import edu.eiu.cse456.lab04.payment.PaymentMethod;
import org.springframework.context.annotation.*;

@Configuration
@ComponentScan(basePackages = "edu.eiu.cse456.lab04")
@Import(HibernateConfig.class)
public class AppConfig {

    @Bean
    @Primary
    public PaymentMethod defaultPaymentMethod() {
        return new CardPayment();
    }
}
