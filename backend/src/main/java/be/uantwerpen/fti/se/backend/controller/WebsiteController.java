package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.website.Website;
import be.uantwerpen.fti.se.backend.repository.WebsiteRepository;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.method.P;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.springframework.web.server.ResponseStatusException;

import javax.swing.text.html.Option;
import java.util.Optional;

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

    @GetMapping("/{id}")
    public Website getWebsites(@PathVariable Long id) {
        logger.info("GET: /websites/{}", id);
        Optional<Website> websiteOptional = websiteRepository.findById(id);
        if (websiteOptional.isPresent()) {
            return websiteOptional.get();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot find user with id: " + id);
        }
    }
    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_access_portal')")
    public void createWebsite(@RequestBody Website website) {
        logger.info("POST: /websites/new");
        websiteRepository.save(website);
    }

    @PostMapping("/edit/{id}")
    @PreAuthorize("hasAuthority('manage_access_portal')")
    public void editWebsite(@PathVariable Long id, @RequestBody Website website_edit) {
        logger.info("PUT: /websites/edit/{}", id);
        Optional<Website> websiteOptional = websiteRepository.findById(id);
        Website website;
        if (websiteOptional.isPresent()) {
            website = websiteOptional.get();
            website.setName(website_edit.getName());
            website.setLink(website_edit.getLink());
            website.setDescription(website_edit.getDescription());
            websiteRepository.save(website);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot find user with id: " + id);
        }
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('manage_access_portal')")
    public void removeWebsite(@PathVariable Long id) {
        logger.info("DELETE: /websites/delete/{}", id);
        websiteRepository.deleteById(id);
    }
}
