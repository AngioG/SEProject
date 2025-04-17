package be.uantwerpen.fti.se.backend.service.MailService;

import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.users.SecureToken;
import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;

@Service
public abstract class MailService {

    protected final Logger logger = LoggerFactory.getLogger(MailService.class.getName());

    @Value("${email}")
    protected String email;
    @Value("${mail_password}")
    private String mailPassword;
    @Value("${FE_url}")
    private String baseUrl;

    public boolean sendEmailSomething(String to) throws MessagingException {
        return sendEmail(to, "Test", "Test body");
    }

    protected boolean sendEmail(User receiver, String subject, String body)
            throws MessagingException {
        return sendEmail(receiver.getEmail(), subject, body);
    }
    protected boolean sendEmail(String receiverMail, String subject, String body)
            throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", true);
        props.put("mail.smtp.starttls.enable", true);
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(email, mailPassword);
                    }
                }
        );

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(email));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(receiverMail));
            message.setText(body);
            message.setSubject(subject);
            Transport.send(message);
            logger.info("Email sent successfully");
            return true;
        }catch (MessagingException e) {
            logger.error(e.getMessage());
            throw new MessagingException("Error sending email");
        }
    }

    public boolean sendRegisterEmail(SecureToken token) throws MessagingException {
        String body = "Hi "+token.getUser().getFirstName()+",\n" +
                "Thank you for registering to Imagineframe!\n" +
                "\n" +
                "There are still two necessary steps before having a fully working Imagineer account: \n" +
                "First of all confirm your email by clicking on this link: \n" +
                baseUrl + "emailValidated/" + token.getToken() +
                "\n\nThen wait for an administrator to approve your account."+
                "In the meantime you can check all the events we have to offer";

        return sendEmail(token.getUser(), "Verify email", body);
    }

    public boolean sendValidateEmail(SecureToken token) throws MessagingException {
        String body = "Hi "+token.getUser().getFirstName()+",\n" +
                "This is the link to confirm your email address: \n" +
                baseUrl + "emailValidated/" + token.getToken();

        return sendEmail(token.getUser(), "Verify email", body);
    }

    public boolean sendForgotPassword(SecureToken token) throws MessagingException {
        String body = "Hi "+token.getUser().getFirstName()+",\n" +
                "There was a request to change your password!\n" +
                "\n" +
                "If you did not make this request then please ignore this email.\n" +
                "\n" +
                "Otherwise, please click this link to change your password: \n" +
                baseUrl + "forgotPassword?token=" + token.getToken();

        return sendEmail(token.getUser(), "Forgot Password", body);
    }

    public boolean sendResetSuccessful(User user) throws MessagingException {


        String body = "Hi "+user.getFirstName()+",\n\n" +
                "Your password has been reset successfully at " + getDateTime();

        return sendEmail(user, "Password Reset", body);
    }

    public boolean sendOrderEmail(User user, List<ShoppingListProduct> products, double price) throws MessagingException {


        String body = "Hi "+user.getFirstName()+",\n\n" +
                "Your order has been completed, at " + getDateTime() +
                "\n\nOrder Recap:";
        for(ShoppingListProduct product : products) {
            body += "\n\t-" + product.getQuantity() + " " +product.getProduct().getName();
        }

        body += "\n\nThe price of the order is " + price + ". \nYour new balance is "+user.getImagineCoinBalance() + " imaginecoins";
        body += "\n\nThank you for your order!\nImagineframe staff";

        return sendEmail(user, "Your order was successful", body);
    }

    private String getDateTime() {
        LocalDateTime myDateObj = LocalDateTime.now();
        DateTimeFormatter myFormatObj = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        return myDateObj.format(myFormatObj);
    }
}


