package be.uantwerpen.fti.se.backend.service.MailService;

import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("DEV")
public class DevMailService extends MailService {

    protected final Logger logger = LoggerFactory.getLogger(DevMailService.class.getName());

    @Override
    protected boolean sendEmail(User receiver, String subject, String body)
            throws MessagingException {
        return super.sendEmail(email, subject, body);
    }

    @Override
    protected boolean sendEmail(String receiverMail, String subject, String body)
            throws MessagingException {
        return super.sendEmail(email, subject, body);
    }
}
