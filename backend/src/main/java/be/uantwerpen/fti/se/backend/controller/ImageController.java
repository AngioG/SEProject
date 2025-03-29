package be.uantwerpen.fti.se.backend.controller;

// Importing required libraries for image manipulation, response handling, etc.
import net.coobird.thumbnailator.Thumbnails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController // Marks this class as a controller for REST API requests
@RequestMapping("/api/images") // Maps all requests in this controller to the "/api/images" endpoint
public class ImageController {

    // Define the path for image uploads in the application
    private static final String UPLOAD_DIR = "src/main/java/be/uantwerpen/fti/se/backend/uploads/";

    // Logger for logging info and errors
    Logger logger = LoggerFactory.getLogger(EventController.class.getName());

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
                // If the image is null, it means the image is corrupted or unsupported
                if (originalImage == null) {
                    throw new RuntimeException("Corrupted or unsupported image format for file: " + filename);
                }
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
            logger.error("Error reading or processing the image: " + e.getMessage());
            return ResponseEntity.status(500).body("Error processing the image: " + e.getMessage());
        } catch (RuntimeException e) {
            // Handle the corrupted image (or any other runtime error)
            logger.error("Corrupted image: " + e.getMessage());
            return ResponseEntity.status(500).body("Unsupported or corrupted image format: " + e.getMessage());
        }

    }
    // POST: Upload an event picture
    @PostMapping("/uploadPicture")
    public ResponseEntity<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("File is empty"); // 400 Bad Request if file is empty
            }
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs(); // Create directory structure if it doesn't exist
            }

            String filePath = UPLOAD_DIR + file.getOriginalFilename();
            Path path = Paths.get(filePath);
            Files.write(path, file.getBytes());

            return ResponseEntity.ok(file.getOriginalFilename()); // 200 OK with filename
        } catch (IOException e) {
            logger.error("Error uploading file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload file"); // 500 Internal Server Error
        }
    }
    // DELETE: Delete an uploaded image by filename
    @DeleteMapping("/{filename}")
    public ResponseEntity<String> deleteImage(@PathVariable String filename) {
        logger.info("DELETE: /api/images/" + filename);

        // Construct the full path to the image file
        Path path = Paths.get(UPLOAD_DIR + filename);

        // Check if the file exists
        if (!Files.exists(path)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Image not found with filename: " + filename);
        }

        try {
            Files.delete(path); // Delete the image file
            return ResponseEntity.ok("Image deleted successfully: " + filename);
        } catch (IOException e) {
            logger.error("Error deleting image: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete image: " + e.getMessage());
        }
    }
}
