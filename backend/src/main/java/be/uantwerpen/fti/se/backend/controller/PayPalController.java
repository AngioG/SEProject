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

    @GetMapping("/payment/success")
    public String paymentSucces(@RequestParam("paymentId") String paymentId, @RequestParam("payerID") String payerId) {
        try {
            Payment payment = payPalService.executePayment(paymentId, payerId);
            if (payment.getState().equals("approved")) {
                return "paymentSuccess";
            }
        } catch (PayPalRESTException e) {
            logger.info("Error occured: ", e);
        }
        return "paymentSuccess";
    }

    @GetMapping("/payment/cancel")
    public String paymentCancel() {
        return "paymentCancel";
    }
    @GetMapping("/payment/error")
    public String paymentError() {
        return "paymentError";
    }
}
