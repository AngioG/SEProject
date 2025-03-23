package be.uantwerpen.fti.se.backend.controller;

// Importing required libraries for image manipulation, response handling, etc.
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

@RestController // Marks this class as a controller for REST API requests
@RequestMapping("/api/images") // Maps all requests in this controller to the "/api/images" endpoint
public class ImageController {

    // Define the path for image uploads in the application
    private static final String UPLOAD_DIR = "src/main/java/be/uantwerpen/fti/se/backend/uploads/";

    // Logger for logging info and errors
    Logger logger = Logger.getLogger(ImageController.class.getName());

    // Method to handle GET requests to fetch an image by its filename
    @GetMapping("/{filename}") // Mapping the request to /api/images/{filename}
    public ResponseEntity<?> getImage(@PathVariable String filename) {
        logger.info("GET: /api/images/" + filename);

        // Construct the full path to the image file based on the upload directory and filename
        Path path = Paths.get(UPLOAD_DIR + filename);

        // Check if the file exists, return a 404 if not
        if (!Files.exists(path)) {
            return ResponseEntity.status(404).body("Image not found with filename: " + filename); // Respond with HTTP 404 if the image doesn't exist
        }

        try {
            // Read the original image from the file system
            BufferedImage originalImage = ImageIO.read(path.toFile());

            // Create a ByteArrayOutputStream to store the resized image in memory
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Resize the image (e.g., limit the size to 200px width and 300px height)
            Thumbnails.of(originalImage)
                    .size(200, 300)  // Set the new size for the image (width=200px, height=300px)
                    .outputFormat("png") // Convert the image to PNG format
                    .toOutputStream(outputStream); // Write the resized image to the output stream

            // Convert the resized image byte array into a Spring Resource (used to send the image as a response)
            ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

            // Return the image in the response with correct content type (image/png)
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)  // Ensure the content type is set as image/png
                    .body(resource); // Send the image as the response body

        } catch (IOException e) {
            logger.severe("Error reading or processing the image: " + e.getMessage());
            return ResponseEntity.status(500).body("Error processing the image: " + e.getMessage());
        }
    }
}
