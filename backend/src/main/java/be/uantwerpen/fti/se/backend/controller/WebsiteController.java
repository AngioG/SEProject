package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.website.Website;
import be.uantwerpen.fti.se.backend.repository.WebsiteRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;

@RestController
@RequestMapping("/websites")
public class WebsiteController {

    @Autowired
    private WebsiteRepository websiteRepository;

    private Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping
    public Iterable<Website> getWebsites() {
        logger.info("GET: /websites");
        return websiteRepository.findAll();
    }

    //@PutMapping


}
