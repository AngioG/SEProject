package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event sampleEvent;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        sampleEvent = new Event(
                "Test Event",
                "Test Description",
                LocalDateTime.of(2025, 3, 16, 10, 30),
                LocalDateTime.of(2025, 3, 16, 12, 30),
                "Test Location",
                null,
                new HashSet<>()
        );
        sampleEvent.setId(1L);
    }

    @Test
    void testGetAllEvents() {
        when(eventRepository.findAll()).thenReturn(List.of(sampleEvent));

        List<Event> events = eventService.getAllEvents();

        assertEquals(1, events.size());
        verify(eventRepository, times(1)).findAll();
    }

    @Test
    void testGetEventById_Success() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(sampleEvent));

        Event event = eventService.getEventById(1L);

        assertEquals("Test Event", event.getTitle());
    }

    @Test
    void testGetEventById_NotFound() {
        when(eventRepository.findById(2L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(ResponseStatusException.class, () -> eventService.getEventById(2L));
        assertEquals("404 NOT_FOUND \"Event not found with id: 2\"", exception.getMessage());
    }

    @Test
    void testDeleteEvent_Success() {
        when(eventRepository.existsById(1L)).thenReturn(true);

        boolean result = eventService.deleteEvent(1L);

        assertTrue(result);
        verify(eventRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteEvent_Fail() {
        when(eventRepository.existsById(2L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> eventService.deleteEvent(2L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Event not found with id: 2", exception.getReason());
    }

    @Test
    void testUpdateEventInformation() {
        EventEditDto editDto = new EventEditDto();
        editDto.setName("Updated Event");
        editDto.setStartTime(LocalDateTime.of(2025, 3, 16, 10, 30));
        editDto.setEndTime(LocalDateTime.of(2025, 3, 16, 12, 30));
        editDto.setLocation("location");
        editDto.setDescription("test");

        when(eventRepository.save(any(Event.class))).thenReturn(sampleEvent);

        Event updatedEvent = eventService.updateEventInformation(sampleEvent, editDto);

        assertEquals("Updated Event", updatedEvent.getTitle());
        assertEquals(LocalDateTime.of(2025, 3, 16, 12, 30), updatedEvent.getEndTime());
        verify(eventRepository, times(1)).save(sampleEvent);
    }

    @Test
    void testAddParticipant_Success() {
        User user = new User();
        user.setId(10L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(sampleEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(sampleEvent);

        eventService.addParticipant(1L, user);

        verify(eventRepository, times(1)).save(sampleEvent);
        assertTrue(sampleEvent.getParticipants().contains(user));
    }

    @Test
    void testAddParticipant_EventNotFound() {
        User user = new User();
        user.setId(10L);
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(ResponseStatusException.class, () -> eventService.addParticipant(1L, user));
        assertEquals("404 NOT_FOUND \"Event not found with id: 1\"", exception.getMessage());
    }

    @Test
    void testRemoveParticipant_Success() {
        User user = new User();
        user.setId(10L);
        sampleEvent.addParticipant(user);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(sampleEvent));
        when(eventRepository.save(any(Event.class))).thenReturn(sampleEvent);

        eventService.removeParticipant(1L, user);

        verify(eventRepository, times(1)).save(sampleEvent);
        assertFalse(sampleEvent.getParticipants().contains(user));
    }

    @Test
    void testRemoveParticipant_EventNotFound() {
        User user = new User();
        user.setId(10L);
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> eventService.removeParticipant(1L, user));
        assertEquals("404 NOT_FOUND \"Event not found with id: 1\"", exception.getMessage());
    }
}

