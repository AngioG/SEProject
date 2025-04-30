package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.controller.WebsiteController;
import be.uantwerpen.fti.se.backend.model.website.Website;
import be.uantwerpen.fti.se.backend.repository.WebsiteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class WebsiteControllerTest {

    @InjectMocks
    private WebsiteController websiteController;

    @Mock
    private WebsiteRepository websiteRepository;

    private Website website;

    @BeforeEach
    void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        website = new Website();
        website.setId(1L);
        website.setName("Test Site");
        website.setLink("https://example.com");
        website.setDescription("Description here");
    }

    @Test
    void testGetWebsites() {
        when(websiteRepository.findAll()).thenReturn(Arrays.asList(website));

        Iterable<Website> result = websiteController.getWebsites();
        assertNotNull(result);
        assertEquals(result, Arrays.asList(website));
    }

    @Test
    void testGetWebsiteByIdExists() {
        when(websiteRepository.findById(1L)).thenReturn(Optional.of(website));

        Website result = websiteController.getWebsites(1L);
        assertNotNull(result);
        assertEquals("Test Site", result.getName());
    }

    @Test
    void testCreateWebsite() {
        websiteController.createWebsite(website);

        verify(websiteRepository, times(1)).save(website);
    }

    @Test
    void testEditWebsite() {
        Website websiteEdit = website;
        websiteEdit.setName("Updated");
        websiteEdit.setLink("https://updated.com");
        websiteEdit.setDescription("Updated desc");

        when(websiteRepository.findById(1L)).thenReturn(Optional.of(website));

        websiteController.editWebsite(1L, websiteEdit);

        verify(websiteRepository, times(1)).save(websiteEdit);
    }

    @Test
    void testRemoveWebsite() {
        websiteController.removeWebsite(website.getId());

        verify(websiteRepository, times(1)).deleteById(website.getId());
    }
}
