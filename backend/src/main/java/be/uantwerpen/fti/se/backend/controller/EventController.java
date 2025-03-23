package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventGetDto;
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.service.EventService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/events")
public class EventController {

    @Autowired
    private EventService eventService;

    private final ModelMapper modelMapper = new ModelMapper();

    Logger logger = Logger.getLogger(EventController.class.getName());

    private static final String UPLOAD_DIR = "src/main/java/be/uantwerpen/fti/se/backend/uploads/";

    // GET all events
    @GetMapping
    public ResponseEntity<List<EventGetDto>> getEvents() {
        try {
            logger.info("GET: /events");

            List<EventGetDto> events = ((List<Event>) eventService.getAllEvents())
                    .stream()
                    .map(event -> modelMapper.map(event, EventGetDto.class))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(events); // 200 OK with events data
        } catch (Exception e) {
            logger.severe("Error fetching events: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null); // 500 Internal Server Error
        }
    }

    // GET an event by ID
    @GetMapping("/{id}")
    public ResponseEntity<EventGetDto> getEventById(@PathVariable Long id) {
        try {
            logger.info("GET: /events/" + id);

            Event event = eventService.getEventById(id);
            EventGetDto eventGetDto = modelMapper.map(event, EventGetDto.class);

            return ResponseEntity.ok(eventGetDto); // 200 OK with event data
        } catch (Exception e) {
            logger.severe("Error fetching event by ID: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null); // 404 Not Found if event not found
        }
    }

    // POST: Update an event
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_events')")
    public ResponseEntity<String> updateEvent(@PathVariable Long id, @RequestBody EventEditDto eventEditDTO) {
        try {
            logger.info("PUT: /events/" + id);

            Event existingEvent = eventService.getEventById(id);
            eventService.updateEventInformation(existingEvent, eventEditDTO);

            return ResponseEntity.ok("Event updated successfully"); // 200 OK with success message
        } catch (Exception e) {
            logger.severe("Error updating event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found"); // 404 Not Found
        }
    }

    // POST: Create a new event
    @PostMapping()
    @PreAuthorize("hasAuthority('manage_events')")
    public ResponseEntity<String> createEvent(@RequestBody EventEditDto eventEditDTO) {
        try {
            logger.info("POST: /events/new");

            Event newEvent = new Event();
            eventService.updateEventInformation(newEvent, eventEditDTO);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Event created successfully"); // 201 Created with success message
        } catch (Exception e) {
            logger.severe("Error creating event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to create event"); // 400 Bad Request
        }
    }

    // DELETE: Delete an event
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_events')")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
        try {
            logger.info("DELETE: /events/" + id);

            eventService.deleteEvent(id);
            return ResponseEntity.ok("Event deleted successfully"); // 200 OK with success message
        } catch (Exception e) {
            logger.severe("Error deleting event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found"); // 404 Not Found if event not found
        }
    }

    // POST: Upload an event picture
    @PostMapping("/uploadPicture")
    public ResponseEntity<String> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("File is empty"); // 400 Bad Request if file is empty
            }

            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs(); // Create directory structure if it doesn't exist
            }

            String filePath = UPLOAD_DIR + file.getOriginalFilename();
            Path path = Paths.get(filePath);
            Files.write(path, file.getBytes());

            return ResponseEntity.ok(file.getOriginalFilename()); // 200 OK with filename
        } catch (IOException e) {
            logger.severe("Error uploading file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to upload file"); // 500 Internal Server Error
        }
    }

    // Exception handling method for validation errors
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errors); // Return validation errors as a response
    }
}
