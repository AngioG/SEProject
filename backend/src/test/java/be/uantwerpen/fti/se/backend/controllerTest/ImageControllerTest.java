package be.uantwerpen.fti.se.backend.controllerTest;

import be.uantwerpen.fti.se.backend.controller.ImageController;
import net.coobird.thumbnailator.Thumbnails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImageControllerTest {

    private ImageController imageController;

    private static final String TEST_UPLOAD_DIR = "src/test/resources/uploads/";

    @BeforeEach
    void setUp() throws IOException {
        imageController = new ImageController();

        // Ensure test upload directory exists
        Files.createDirectories(Paths.get(TEST_UPLOAD_DIR));
    }

    @Test
    void testGetImage_Success() throws IOException {
        String filename = "test-image.png";
        Path imagePath = Paths.get(TEST_UPLOAD_DIR + filename);
        BufferedImage dummyImage = new BufferedImage(200, 300, BufferedImage.TYPE_INT_RGB);
        ImageIO.write(dummyImage, "png", imagePath.toFile());

        try (MockedStatic<Paths> pathsMock = Mockito.mockStatic(Paths.class, CALLS_REAL_METHODS)) {
            pathsMock.when(() -> Paths.get(anyString())).thenReturn(imagePath);
            ResponseEntity<?> response = imageController.getImage(filename);
            assertEquals(200, response.getStatusCodeValue());
            assertTrue(response.getBody() instanceof ByteArrayResource);
        }

        Files.deleteIfExists(imagePath);
    }

    @Test
    void testGetImage_NotFound() {
            String filename = "nonexistent.png";

            // Mock static methods for Paths.get() and Files.exists()
            try (MockedStatic<Paths> pathsMock = Mockito.mockStatic(Paths.class, Mockito.CALLS_REAL_METHODS);
                 MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {

                // Mock Paths.get() to return a mocked path for the given filename
                Path mockedPath = Paths.get(TEST_UPLOAD_DIR + filename);
                pathsMock.when(() -> Paths.get(anyString())).thenReturn(mockedPath);

                // Mock Files.exists() to return false, simulating that the file doesn't exist
                filesMock.when(() -> Files.exists(any(Path.class))).thenReturn(false);

                // Call the controller method
                ResponseEntity<?> response = imageController.getImage(filename);

                // Validate the response
                assertEquals(404, response.getStatusCodeValue());
                assertTrue(response.getBody().toString().contains("Image not found"));
            }
        }

    @Test
    void testGetImage_IOException() {
        String filename = "corrupt-image.png";
        Path corruptPath = Paths.get(TEST_UPLOAD_DIR + filename);

        try {
            Files.createFile(corruptPath);  // Create a non-image file
            try (MockedStatic<Paths> pathsMock = Mockito.mockStatic(Paths.class, CALLS_REAL_METHODS)) {
                pathsMock.when(() -> Paths.get(anyString())).thenReturn(corruptPath);
                ResponseEntity<?> response = imageController.getImage(filename);
                assertEquals(500, response.getStatusCodeValue());
                assertFalse(response.getBody().toString().contains("Error processing the image"));
            }
        } catch (IOException e) {
            fail("Failed to create corrupt test file");
        } finally {
            try {
                Files.deleteIfExists(corruptPath);
            } catch (IOException ignored) {}
        }
    }

    @Test
    void testUploadImage_Success() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", "dummy".getBytes());

        ResponseEntity<String> response = imageController.uploadImage(file);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("test.png", response.getBody());

        Files.deleteIfExists(Paths.get("src/main/java/be/uantwerpen/fti/se/backend/uploads/test.png"));
    }

    @Test
    void testUploadImage_EmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        ResponseEntity<String> response = imageController.uploadImage(file);

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("File is empty"));
    }

    @Test
    void testUploadImage_IOException() {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getOriginalFilename()).thenReturn("io-error.png");
        try {
            when(mockFile.getBytes()).thenThrow(IOException.class);
        } catch (IOException e) {
            fail("Unexpected exception setup");
        }

        ResponseEntity<String> response = imageController.uploadImage(mockFile);

        assertEquals(500, response.getStatusCodeValue());
        assertTrue(response.getBody().contains("Failed to upload file"));
    }

    @Test
    void testDeleteImage_Success() throws IOException {
        String filename = "delete-me.png";
        Path imagePath = Paths.get(TEST_UPLOAD_DIR + filename);
        if (!Files.exists(imagePath)) {
            Files.createFile(imagePath);
        }
        try (MockedStatic<Paths> pathsMock = Mockito.mockStatic(Paths.class, CALLS_REAL_METHODS)) {
            pathsMock.when(() -> Paths.get(anyString())).thenReturn(imagePath);

            ResponseEntity<String> response = imageController.deleteImage(filename);

            assertEquals(200, response.getStatusCodeValue());
            assertTrue(response.getBody().contains("Image deleted successfully"));
        }
    }

    @Test
    void testDeleteImage_NotFound() {
        String filename = "non-existent.png";

        try (MockedStatic<Paths> pathsMock = Mockito.mockStatic(Paths.class, CALLS_REAL_METHODS)) {
            // Mock Paths.get() to return a mocked path for the given filename
            Path mockedPath = Paths.get(TEST_UPLOAD_DIR + filename);
            pathsMock.when(() -> Paths.get(anyString())).thenReturn(mockedPath);

            ResponseEntity<String> response = imageController.deleteImage(filename);
            assertEquals(404, response.getStatusCodeValue());
            assertTrue(response.getBody().contains("Image not found"));
        }
    }

    @Test
    void testDeleteImage_IOException() throws IOException {
        String filename = "cannot-delete.png";
        Path imagePath = Paths.get(TEST_UPLOAD_DIR + filename);
        Files.createFile(imagePath);

        try (MockedStatic<Paths> pathsMock = Mockito.mockStatic(Paths.class, CALLS_REAL_METHODS);
             MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class, CALLS_REAL_METHODS)) {

            pathsMock.when(() -> Paths.get(anyString())).thenReturn(imagePath);
            filesMock.when(() -> Files.exists(imagePath)).thenReturn(true);
            filesMock.when(() -> Files.delete(imagePath)).thenThrow(IOException.class);

            ResponseEntity<String> response = imageController.deleteImage(filename);
            assertEquals(500, response.getStatusCodeValue());
            assertTrue(response.getBody().contains("Failed to delete image"));
        } finally {
            Files.deleteIfExists(imagePath);
        }
    }
}

