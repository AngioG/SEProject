package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.paypal.PayPalPayment;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/paypal")
@RequiredArgsConstructor
public class PayPalController {

    @Autowired
    private final PayPalService payPalService;

    @Autowired
    public UserRepository userRepository;

    Logger logger = LoggerFactory.getLogger(PayPalController.class);

    @PostMapping("/create")
    @PreAuthorize("hasAuthority('add_money_paypal')")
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


    @PostMapping("/payment/success/{paymentId}/{payerId}")
    @PreAuthorize("hasAuthority('add_money_paypal')")
    public String paymentSuccess(@PathVariable String paymentId, @PathVariable String payerId) {
        logger.info("POST: /paypal/payment/success/{}/{}", paymentId, payerId);

        // Get the user id of the logged-in user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Long userId = user.getId();
        try {
            Payment payment = payPalService.executePayment(paymentId, payerId);
            if (payment.getState().equals("approved")) {
                String amount = payment.getTransactions().get(0).getAmount().getTotal();
                payPalService.addCoinsById(userId, Double.parseDouble(amount) * payPalService.getConversionRate());
                return "paymentSuccess";
            }
        } catch (PayPalRESTException e) {
            logger.info("Error occured: ", e);
            return "error";
        }
        return "paymentSuccess";
    }

    @GetMapping("/conversion_rate")
    @PreAuthorize("hasAuthority('see_conversion_rate')")
    public double getConversionRate() {
        logger.info("GET: /paypal/conversion_rate");
        return payPalService.getConversionRate();
    }

    @PostMapping("/conversion_rate/{newRate}")
    @PreAuthorize("hasAuthority('edit_conversion_rate')")
    public void setConversionRate(@PathVariable double newRate) {
        logger.info("POST: /paypal/conversion_rate/{}", newRate);
        payPalService.setConversionRate(newRate);
    }
}
