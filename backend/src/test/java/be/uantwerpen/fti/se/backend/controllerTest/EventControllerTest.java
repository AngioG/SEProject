package be.uantwerpen.fti.se.backend.controllerTest;

import be.uantwerpen.fti.se.backend.controller.EventController;
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.security.IFUserDetailsService;
import be.uantwerpen.fti.se.backend.security.JWTFilter;
import be.uantwerpen.fti.se.backend.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private EventService eventService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EventRepository eventRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Event event;
    private User user;

    @BeforeEach
    void setup() {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        // Create event
        event = new Event();
        event.setId(1L);
        event.setName("Test Event");
        event.setDuration(0);
        event.setDate(LocalDateTime.now());
        event.setDescription("test");

        eventRepository.deleteAll();
        userRepository.deleteAll();

        // Manually set authentication
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("manage_events"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    // ✅ BASIC SCENARIOS

    @Test
    void testGetAllEvents() throws Exception {
        when(eventService.getAllEvents()).thenReturn(List.of(event));

        mockMvc.perform(get("/api/events")).andExpect(status().isOk());
    }

    @Test
    void testUpdateEvent() throws Exception {
        EventEditDto eventEditDto = new EventEditDto();
        eventEditDto.setId(2L);
        eventEditDto.setName("Edit Event");
        eventEditDto.setDuration(2);
        eventEditDto.setDate(LocalDateTime.now());
        eventEditDto.setDescription("Edit");
        eventEditDto.setLocation("location");
        when(eventRepository.findById(1L)).thenReturn(Optional.ofNullable(event));
        when(eventService.updateEventInformation(any(Event.class), any(EventEditDto.class))).thenReturn(event);

        mockMvc.perform(put("/api/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventEditDto)))
                .andExpect(status().isOk())
                .andExpect(content().string("Event updated successfully"));
    }

    @Test
    void testCreateEvent() throws Exception {
        EventEditDto eventEditDto = new EventEditDto();
        eventEditDto.setId(2L);
        eventEditDto.setName("Edit Event");
        eventEditDto.setDuration(2);
        eventEditDto.setDate(LocalDateTime.now());
        eventEditDto.setDescription("Edit");
        eventEditDto.setLocation("location");
        when(eventService.updateEventInformation(any(Event.class), any(EventEditDto.class))).thenReturn(event);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eventEditDto)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Event created successfully"));
    }

    @Test
    void testDeleteEventSuccess() throws Exception {
        when(eventService.getEventById(1L)).thenReturn(event);
        when(eventService.deleteEvent(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Event and associated image deleted successfully"));
    }

    // ✅ EDGE CASES

    @Test
    void testGetEventById_NotFound() throws Exception {
        when(eventService.getEventById(99L)).thenThrow(new NoSuchElementException("Event not found"));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateEvent_NotFound() throws Exception {
        when(eventService.getEventById(99L)).thenThrow(new NoSuchElementException());

        mockMvc.perform(put("/api/events/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EventEditDto())))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Event not found"));
    }

    @Test
    void testJoinEvent_UserNotFound() throws Exception {
        UserGetDto userGetDto = new UserGetDto();
        userGetDto.setId(999L);

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/events/join/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userGetDto)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found!"));
    }

    @Test
    void testLeaveEvent_UserNotFound() throws Exception {
        UserGetDto userGetDto = new UserGetDto();
        userGetDto.setId(999L);

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/events/leave/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userGetDto)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found!"));
    }

    @Test
    void testDeleteEvent_EventNotFound() throws Exception {
        when(eventService.getEventById(999L)).thenReturn(null);

        mockMvc.perform(delete("/api/events/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Event not found"));
    }

    @Test
    void testCreateEvent_BadRequest() throws Exception {
        when(eventService.updateEventInformation(any(Event.class), any(EventEditDto.class)))
                .thenThrow(new RuntimeException("Failed to create"));

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EventEditDto())))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Failed to create event"));
    }

    @Test
    void testJoinEvent_InternalServerError() throws Exception {
        UserGetDto userGetDto = new UserGetDto();
        userGetDto.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doThrow(new RuntimeException("Fail")).when(eventService).addParticipant(1L, user);

        mockMvc.perform(put("/api/events/join/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userGetDto)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("An error occurred while processing the request"));
    }




    @Test
    void testValidationErrorHandling() throws Exception {
        // Force a validation exception handler
        String invalidJson = "{ \"invalidField\": \"invalid\" }";
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}