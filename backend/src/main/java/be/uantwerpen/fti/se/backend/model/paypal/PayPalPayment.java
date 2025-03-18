package be.uantwerpen.fti.se.backend.model.paypal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayPalPayment {
    Double amount;
    String currency;
    String method;
    String intent;
    String description;
    String cancelUrl;
    String successUrl;
}
