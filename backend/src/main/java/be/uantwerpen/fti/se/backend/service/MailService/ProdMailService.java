package be.uantwerpen.fti.se.backend.service.MailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("PROD")
public class ProdMailService extends MailService {

    protected final Logger logger = LoggerFactory.getLogger(ProdMailService.class.getName());

}
