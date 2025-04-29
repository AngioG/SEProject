package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.service.EventService;
import be.uantwerpen.fti.se.backend.service.ImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/image")
public class ImageController
{
    @Autowired
    private ImageService imageService;

    Logger logger = LoggerFactory.getLogger(EventService.class.getName());

    @GetMapping("/{name}")
    public ResponseEntity<byte[]> getImage(@PathVariable("name") String name)
    {
        logger.info("FETCHING image");
        ImageData image = imageService.getImageData(name);
        logger.info("Returning image: {}, size: {}", image.getName(), image.getImageData().length);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getType()))
                .body(image.getImageData());
    }
}
