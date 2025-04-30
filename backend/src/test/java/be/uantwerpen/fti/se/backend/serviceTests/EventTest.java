package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.repository.ImageDataRepository;
import be.uantwerpen.fti.se.backend.service.ImageService;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class EventTest {
    @Mock
    private ImageDataRepository imageDataRepository;
    @InjectMocks
    private ImageService imageService;

    @Test
    void testEventConstructorAndGetters() throws IOException {
        Event event = new Event("Sample Event", "Description", LocalDateTime.of(2025, 3, 16, 10, 30), LocalDateTime.of(2025, 3, 16, 12, 30), "Location",null , null);

        assertEquals("Sample Event", event.getTitle());
        assertEquals("Description", event.getDescription());
        assertEquals(LocalDateTime.of(2025, 3, 16, 10, 30), event.getStartTime());
        assertEquals(LocalDateTime.of(2025, 3, 16, 12, 30), event.getEndTime());
        assertEquals("Location", event.getLocation());
        assertNull(event.getCoverPicture());
    }

    @Test
    void testAddAndRemoveParticipant() {
        Event event = new Event();
        User user = new User();
        user.setId(1L);

        event.addParticipant(user);
        assertTrue(event.getParticipants().contains(user));

        event.removeParticipant(user);
        assertFalse(event.getParticipants().contains(user));
    }

    @Test
    void testDefaultConstructor() {
        Event event = new Event();
        assertEquals("default", event.getTitle());
        assertEquals("default", event.getDescription());
        assertEquals("default", event.getLocation());
        assertNull(event.getStartTime());
        assertNull(event.getEndTime());
        assertNull(event.getCoverPicture());
        assertNotNull(event.getParticipants());
    }
}
