package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.users.User;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    @Test
    void testEventConstructorAndGetters() {
        LocalDateTime dateTime = LocalDateTime.now();
        Event event = new Event("Sample Event", "Description", dateTime, 60, "Location", "cover.png", null);

        assertEquals("Sample Event", event.getTitle());
        assertEquals("Description", event.getDescription());
        assertEquals(dateTime, event.getDate());
        assertEquals(60, event.getDuration());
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
        assertNull(event.getDate());
        assertNull(event.getCoverPictureURL());
        assertNotNull(event.getParticipants());
    }
}
