package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import be.uantwerpen.fti.se.backend.model.events.dto.EventCreateDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventUpdateAPIDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class CalendarEventsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @Mock
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Event new_event;
    private User user;

    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        // Create event
        new_event = new Event();
        new_event.setId(1L);
        new_event.setTitle("Test Event");
        new_event.setDescription("Test Description");
        new_event.setStartTime(LocalDateTime.of(2025, 4, 1, 10, 0));
        new_event.setEndTime(LocalDateTime.of(2025, 4, 1, 12, 0));
        new_event.setLocation("Test Location");
        new_event.setOrganizer("Test Organizer");
        new_event.setTimeZone("UTC");
        new_event.setStatus(EventStatus.planned); // Assuming you have an Event.Status enum
        new_event.setParticipants(new HashSet<>());

        // Clear repository
        eventRepository.deleteAll();
        eventRepository.save(new_event);

        // Mock the repository to return the event when findById is called
        Mockito.when(eventRepository.findById(1L)).thenReturn(Optional.of(new_event));

        // Set authentication manually
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_events")
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    // ✅ BASIC SCENARIOS

    @Test
    void testGetEvents() throws Exception {
        when(eventService.searchByStartAndEndDate(any(), any())).thenReturn(List.of(new_event));

        mockMvc.perform(get("/api/v1/calendar/events")
                        .param("startDate", "2025-04-01T00:00:00")
                        .param("endDate", "2025-04-30T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.events[0].title").value("Test Event"));
    }

    @Test
    void testCreateEvent() throws Exception {
        EventCreateDto eventCreateDto = new EventCreateDto();
        eventCreateDto.setTitle("New Event");
        eventCreateDto.setDescription("New Event Description");
        eventCreateDto.setStartTime("2025-04-01T10:00:00Z");
        eventCreateDto.setEndTime("2025-04-01T12:00:00Z");
        eventCreateDto.setLocation("Test Location");

        when(eventService.createNewEvent(any())).thenReturn(new_event);

        mockMvc.perform(post("/api/v1/calendar/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventCreateDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.message").value("Event created successfully."));
    }

    @Test
    void testUpdateEvent() throws Exception {
        EventUpdateAPIDto eventUpdateAPIDto = new EventUpdateAPIDto();
        eventUpdateAPIDto.setTitle("Updated Event");

        when(eventRepository.findById(1L)).thenReturn(Optional.of(new_event));

        mockMvc.perform(put("/api/v1/calendar/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventUpdateAPIDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Event updated successfully."));
    }

    @Test
    void testDeleteEvent() throws Exception {
        mockMvc.perform(delete("/api/v1/calendar/events/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.message").value("Event deleted successfully."));
    }

    @Test
    void testGetEventDetails() throws Exception {

        when(eventService.getEventById(1L)).thenReturn(new_event);
        when(eventService.generateAttendeesForAPI(any())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/calendar/events/1"))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.title").value("Test Event"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.location").value("Test Location"))
                .andExpect(jsonPath("$.organizer").value("Test Organizer"))
                .andExpect(jsonPath("$.timeZone").value("UTC"))
                .andExpect(jsonPath("$.status").value("planned")); // if you lowercase in your controller
    }



    // ✅ EDGE CASES

    @Test
    void testGetEvents_InvalidDateFormat() throws Exception {
        // Mock the service to throw a DateTimeParseException when called
        when(eventService.searchByStartAndEndDate(anyString(), anyString()))
                .thenThrow(new DateTimeParseException("Invalid date", "invalid-date", 0));

        mockMvc.perform(get("/api/v1/calendar/events")
                        .param("startDate", "invalid-date")
                        .param("endDate", "invalid-date"))
                .andExpect(status().isBadRequest());
    }


    @Test
    void testUpdateEvent_NotFound() throws Exception {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        EventUpdateAPIDto eventUpdateAPIDto = new EventUpdateAPIDto();
        eventUpdateAPIDto.setTitle("Updated Title");

        mockMvc.perform(put("/api/v1/calendar/events/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventUpdateAPIDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Event not found with id: 999"));
    }

    @Test
    void testGetEventDetails_NotFound() throws Exception {
        when(eventService.getEventById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: 999"));

        mockMvc.perform(get("/api/v1/calendar/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Event not found with id: 999"));
    }

}
