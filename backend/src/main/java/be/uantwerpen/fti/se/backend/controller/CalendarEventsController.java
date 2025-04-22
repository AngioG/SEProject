package be.uantwerpen.fti.se.backend.controller;
import be.uantwerpen.fti.se.backend.model.events.dto.EventCreateDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventUpdateAPIDto;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import be.uantwerpen.fti.se.backend.model.events.Event;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/calendar/events")
public class CalendarEventsController {
    @Autowired
    EventService eventService;
    @Autowired
    EventRepository eventRepository;


    @GetMapping
    public ResponseEntity<?> getEvents(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "UTC") String timeZone
    ) {
        if (startDate == null || endDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate and endDate are required.");
        }

        try {
            List<Event> filteredEvents = eventService.searchByStartAndEndDate(startDate, endDate);

            // Map each Event to response format
            List<Map<String, Object>> eventList = filteredEvents.stream().map(event -> Map.of(
                    "id", event.getId(),
                    "title", event.getTitle(),
                    "description", event.getDescription(),
                    "startTime", event.getStartTime().toString(),
                    "endTime", event.getEndTime(),
                    "timeZone", event.getTimezone() != null ? event.getTimezone() : "UTC",
                    "location", event.getLocation(),
                    "organizer", event.getOrganizer() != null ? event.getOrganizer() : "iMagineLab",
                    "attendees", event.getParticipants().stream().map(p -> p.getFirstName() + ' ' + p.getLastName()).toList(),
                    "status", event.getStatus() != null ? event.getStatus().toString().toLowerCase() : "planned"
            )).toList();
            return ResponseEntity.ok(Map.of("events", eventList));
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date format. Use ISO 8601.");
        }
    }

    // 2. Create a Calendar Event
    @PostMapping
    public ResponseEntity<?> createEvent(@Valid @RequestBody EventCreateDto eventCreateDto) {
        // validate and create event
        // CalendarEvent created = eventService.createEvent(request);
        Event newEvent = eventService.createNewEvent(eventCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of("id", newEvent.getId(), "message", "Event created successfully.")
        );
    }

    // 3. Update a Calendar Event
    @PutMapping("/{eventId}")
    public ResponseEntity<?> updateEvent(
            @PathVariable Long eventId,
            @RequestBody EventUpdateAPIDto updates
    ) {
        // boolean updated = eventService.updateEvent(eventId, updates);
        // if (!updated) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        try {
            Event event = eventRepository.findById(eventId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + eventId));

            eventService.updateEventForAPI(event, updates);
            return ResponseEntity.ok(Map.of("message", "Event updated successfully."));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getReason()));
        }
    }

    // 4. Delete a Calendar Event
    @DeleteMapping("/{eventId}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long eventId) {
        // boolean deleted = eventService.deleteEvent(eventId);
        // if (!deleted) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        eventService.deleteEvent(eventId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(
                Map.of("message", "Event deleted successfully.")
        );
    }

    // 5. Get Event Details
    @GetMapping("/{eventId}")
    public ResponseEntity<?> getEventDetails(@PathVariable Long eventId) {
        // CalendarEvent event = eventService.getEventById(eventId);
        // if (event == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        try {
            Event event = eventRepository.findById(eventId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + eventId));
            List<String> attendees = eventService.generateAttendeesForAPI(event);
            return ResponseEntity.ok(
                    Map.of(
                            "id", event.getId(),
                            "title", event.getTitle(),
                            "description", event.getDescription(),
                            "startTime", event.getStartTime().format(DateTimeFormatter.ISO_DATE_TIME),
                            "endTime", event.getEndTime().format(DateTimeFormatter.ISO_DATE_TIME),
                            "timeZone", event.getTimezone(),
                            "location", event.getLocation(),
                            "organizer", event.getOrganizer(),
                            "attendees", attendees,
                            "status", event.getStatus()
                    )
            );
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getReason()));
        }
    }
}
