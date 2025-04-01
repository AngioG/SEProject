package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.service.ImageService;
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

    @GetMapping("/{name}")
    public ResponseEntity<byte[]> getImage(@PathVariable("name") String name)
    {
        ImageData image = imageService.getImageData(name);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf(image.getType()))
                .body(image.getImageData());
    }
}
