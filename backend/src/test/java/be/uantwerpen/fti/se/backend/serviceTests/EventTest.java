package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.users.User;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    @Test
    void testEventConstructorAndGetters() {
        Event event = new Event("Sample Event", "Description", LocalDateTime.of(2025, 3, 16, 10, 30), LocalDateTime.of(2025, 3, 16, 12, 30), "Location", "cover.png", null);

        assertEquals("Sample Event", event.getTitle());
        assertEquals("Description", event.getDescription());
        assertEquals(LocalDateTime.of(2025, 3, 16, 10, 30), event.getStartTime());
        assertEquals(LocalDateTime.of(2025, 3, 16, 12, 30), event.getEndTime());
        assertEquals("Location", event.getLocation());
        assertEquals("cover.png", event.getCoverPictureURL());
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
        assertNull(event.getTitle());
        assertNull( event.getDescription());
        assertNull(event.getLocation());
        assertNull(event.getStartTime());
        assertNull(event.getEndTime());
        assertNull(event.getCoverPictureURL());
        assertNotNull(event.getParticipants());
    }
}
