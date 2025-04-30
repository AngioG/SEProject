package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventGetDto;
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.EventService;
import be.uantwerpen.fti.se.backend.service.ImageService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@RestController // Marks this class as a controller that handles HTTP requests for the REST API
@RequestMapping("/events") // Maps all requests starting with /api/events to this controller
public class EventController {

    // Injecting the EventService to manage event-related logic
    @Autowired
    private EventService eventService;

    @Autowired
    UserRepository userRepository;

    // Logger to log important actions for debugging and monitoring purposes
    Logger logger = LoggerFactory.getLogger(EventController.class.getName());
    @Autowired
    private ImageService imageService;


    // GET all events with appropriate security roles
    @GetMapping
    @PreAuthorize("hasAuthority('see_events')")
    public ResponseEntity<List<EventGetDto>> getEvents() {
        try {
            logger.info("GET: /events");

            List<EventGetDto> events = new ArrayList<>();
            for(Event event : eventService.getAllEvents()) events.add(new EventGetDto(event));

            return ResponseEntity.ok(events); // 200 OK with events data
        } catch (Exception e) {
            logger.error("Error fetching events: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null); // 500 Internal Server Error
        }
    }

    // GET an event by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('see_events')")
    public ResponseEntity<EventGetDto> getEventById(@PathVariable Long id) {
        try {
            logger.info("GET: /events/" + id);

            Event event = eventService.getEventById(id);
            EventGetDto eventGetDto = new EventGetDto(event);

            return ResponseEntity.ok(eventGetDto); // 200 OK with event data
        } catch (Exception e) {
            logger.error("Error fetching event by ID: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null); // 404 Not Found if event not found
        }
    }

    // PUT: Update an existing event by ID using EventEditDTO
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_events')")
    public ResponseEntity<String> updateEvent(@PathVariable Long id, @RequestPart("event") EventEditDto eventEditDTO, @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        try {
            logger.info("PUT: /events/" + id);

            Event existingEvent = eventService.getEventById(id);
            if (imageFile != null && !imageFile.isEmpty())
            {
                ImageData oldImage = null;
                if (existingEvent.getCoverPicture() != null) oldImage = existingEvent.getCoverPicture();

                ImageData image = imageService.uploadImage(imageFile);
                existingEvent.setCoverPicture(image);

                if (oldImage != null) imageService.deleteImage(oldImage);
            }
            eventService.updateEventInformation(existingEvent, eventEditDTO);

            return ResponseEntity.ok("Event updated successfully"); // 200 OK with success message
        } catch (Exception e) {
            logger.error("Error updating event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found"); // 404 Not Found
        }
    }
    @PutMapping("/join/{id}")
    @PreAuthorize("hasAuthority('join_events')")
    public ResponseEntity<String> joinEvent(@PathVariable Long id, @RequestBody UserGetDto userGetDto) {
        try {
            // Log the update request
            logger.info("PUT: /events/join/" + id);

            // Check if the user exists
            Optional<User> optionalUser = userRepository.findById(userGetDto.getId());
            if (optionalUser.isEmpty()) {
                // User not found, return a 404 status with an error message
                logger.info("User not found!");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found!");
            }
            // Get the user and add them to the event's participants
            User user = optionalUser.get();
            logger.info("User found");
            eventService.addParticipant(id, user);
            logger.info("Added the participant");
            // Return a success message and HTTP status 200 (OK)
            return ResponseEntity.status(HttpStatus.OK).body("User successfully joined the event");
        } catch (RuntimeException e) {
            // Log the error for debugging purposes
            logger.error("Error joining event: " + e.getMessage(), e);
            // Return a 500 status with a generic error message
            return  ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while processing the request");
        }
    }

    @PutMapping("/leave/{id}")
    @PreAuthorize("hasAuthority('join_events')")
    public ResponseEntity<String> leaveEvent(@PathVariable Long id, @RequestBody UserGetDto userGetDto) {
        try {
            // Log the update request
            logger.info("PUT: /events/leave/" + id);
            // Check if the user exists
            Optional<User> optionalUser = userRepository.findById(userGetDto.getId());
            if (optionalUser.isEmpty()) {
                // User not found, return a 404 status with an error message
                logger.info("User not found!");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found!");
            }
            // Get the user and remove them from event's participants
            User user = optionalUser.get();
            logger.info("User found");
            eventService.removeParticipant(id, user);
            logger.info("removed the participant");
            // Return a success message and HTTP status 200 (OK)
            return ResponseEntity.status(HttpStatus.OK).body("User successfully left the event");
        } catch (RuntimeException e) {
            // Log the error for debugging purposes
            logger.error("Error joining event: " + e.getMessage(), e);
            // Return a 500 status with a generic error message
            return  ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while processing the request");
        }
    }


    // POST: Create a new event
    @PostMapping()
    @PreAuthorize("hasAuthority('manage_events')")
    public ResponseEntity<String> createEvent(@RequestPart("event") EventEditDto eventEditDTO, @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException {
        try {
            logger.info("POST: /events/new");

            Event newEvent = new Event();
            if (imageFile != null && !imageFile.isEmpty())
            {
                ImageData image = imageService.uploadImage(imageFile);
                newEvent.setCoverPicture(image);
            }
            eventService.updateEventInformation(newEvent, eventEditDTO);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Event created successfully"); // 201 Created with success message
        } catch (RuntimeException e) {
            logger.error("Error creating event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to create event"); // 400 Bad Request
        }
    }

    // DELETE: Delete an event and its associated image
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_events')")
    public ResponseEntity<String> deleteEvent(@PathVariable Long id) {
        try {
            logger.info("DELETE: /events/" + id);

            // Fetch the event to get the image filename
            Event event = eventService.getEventById(id);
            if(event == null){
                throw new NoSuchElementException("There is no event matching the given id.");
            }
            // Delete the event from the database
            eventService.deleteEvent(id);

            return ResponseEntity.ok("Event and associated image deleted successfully"); // 200 OK with success message

        } catch (NoSuchElementException e){
            // Handle NoSuchElementException separately to return 404 Not Found
            logger.error("Event not found: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Event not found"); // 404 Not Found with appropriate message
        }
        catch (Exception e) {
            logger.error("Error deleting event: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting event"); // 500 Internal Server Error
        }
    }




    // Exception handling method for validation errors
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        // Iterate over all validation errors
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            // Extract the field name and the error message
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();

            // Add the error message to the map with the field name as the key
            errors.put(fieldName, errorMessage);
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errors); // Return validation errors as a response
    }
}
