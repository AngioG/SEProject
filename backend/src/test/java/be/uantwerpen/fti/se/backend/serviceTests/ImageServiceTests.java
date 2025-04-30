package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.repository.ImageDataRepository;
import be.uantwerpen.fti.se.backend.service.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ImageServiceTests {

    @Mock
    private ImageDataRepository imageDataRepository;

    @InjectMocks
    private ImageService imageService;

    private ImageData testImage;
    private final String imageName = "testImage.jpg";
    private final byte[] imageData = "imageData".getBytes();
    private final String imageType = "image/jpg";

    @BeforeEach
    void setup() {
        testImage = new ImageData();
        testImage.setName(imageName);
        testImage.setImageData(imageData);
        testImage.setType(imageType);
    }

    @Test
    void testUploadImage_WhenImageDoesNotExist()
    {
        when(imageDataRepository.findByName(imageName)).thenReturn(Optional.empty());
        when(imageDataRepository.save(any(ImageData.class))).thenReturn(testImage);

        ImageData uploadedImage = imageService.uploadImage(imageName, imageType, imageData);

        verify(imageDataRepository, times(1)).save(any(ImageData.class));
        assertEquals(imageName, uploadedImage.getName());
        assertArrayEquals(imageData, uploadedImage.getImageData());
    }

    @Test
    void testUploadImage_WhenImageAlreadyExists() throws IOException {
        when(imageDataRepository.findByName(imageName)).thenReturn(Optional.of(testImage));

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () -> {
            imageService.uploadImage(imageName, imageType, imageData);
        });

        assertEquals(HttpStatus.CONFLICT, thrown.getStatusCode());
        assertEquals("Image already exists", thrown.getReason());
    }

    @Test
    void testGetImageData_WhenImageExists() {
        when(imageDataRepository.findByName(imageName)).thenReturn(Optional.of(testImage));

        ImageData retrievedImage = imageService.getImageData(imageName);

        assertNotNull(retrievedImage);
        assertEquals(imageName, retrievedImage.getName());
        assertArrayEquals(imageData, retrievedImage.getImageData());
    }

    @Test
    void testGetImageData_WhenImageNotFound() {
        when(imageDataRepository.findByName(imageName)).thenReturn(Optional.empty());

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () -> {
            imageService.getImageData(imageName);
        });

        assertEquals(HttpStatus.NOT_FOUND, thrown.getStatusCode());
        assertEquals("Image not found", thrown.getReason());
    }

    @Test
    void testDeleteImage_WhenImageExists() {
        when(imageDataRepository.findByName(imageName)).thenReturn(Optional.of(testImage));

        imageService.deleteImage(testImage);

        verify(imageDataRepository, times(1)).delete(testImage);
    }

    @Test
    void testDeleteImage_WhenImageDoesNotExist() {
        when(imageDataRepository.findByName(imageName)).thenReturn(Optional.empty());

        imageService.deleteImage(null);

        verify(imageDataRepository, never()).delete(any(ImageData.class));
    }
}
