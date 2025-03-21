package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.paypal.PayPalPayment;
import be.uantwerpen.fti.se.backend.service.PayPalService;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Payment;
import com.paypal.base.rest.PayPalRESTException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/paypal")
@RequiredArgsConstructor
public class PayPalController {

    @Autowired
    private final PayPalService payPalService;

    Logger logger = LoggerFactory.getLogger(PayPalController.class);

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(@RequestBody PayPalPayment payPalPayment) {
        logger.info("POST: /paypal/create");
        try {
            Payment payment = payPalService.createPayment(
                    payPalPayment.getAmount(),
                    payPalPayment.getCurrency(),
                    payPalPayment.getMethod(),
                    payPalPayment.getIntent(),
                    payPalPayment.getDescription(),
                    payPalPayment.getCancelUrl(),
                    payPalPayment.getSuccessUrl());
            for (Links links: payment.getLinks()) {
                if (links.getRel().equals("approval_url")) {
                    return ResponseEntity.ok(links.getHref());
                }
            }
        } catch (PayPalRESTException e) {
            logger.info("Error occured: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Payment creation failed: " + e.getMessage());
        }
        return null;
    }


    @PostMapping("/payment/success/{userId}/{paymentId}/{payerId}")
    public String paymentSucces(@PathVariable Long userId, @PathVariable String paymentId, @PathVariable String payerId) {
        logger.info("POST: /paypal/payment/success/{}/{}/{}", userId, paymentId, payerId);
        try {
            Payment payment = payPalService.executePayment(paymentId, payerId);
            if (payment.getState().equals("approved")) {
                String amount = payment.getTransactions().get(0).getAmount().getTotal();
                payPalService.addCoinsById(userId, (int) Double.parseDouble(amount));
                return "paymentSuccess";
            }
        } catch (PayPalRESTException e) {
            logger.info("Error occured: ", e);
            return "error";
        }
        return "paymentSuccess";
    }
}
