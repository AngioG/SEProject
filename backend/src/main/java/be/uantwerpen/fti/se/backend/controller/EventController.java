package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventGetDto;
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.EventService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController // Marks this class as a controller that handles HTTP requests for the REST API
@RequestMapping("/api/events") // Maps all requests starting with /api/events to this controller
public class EventController {

    // Injecting the EventService to manage event-related logic
    @Autowired
    private EventService eventService;

    @Autowired
    UserRepository userRepository;

    // Creating a ModelMapper instance to map between Event entities and DTOs
    private final ModelMapper modelMapper = new ModelMapper();

    // Logger to log important actions for debugging and monitoring purposes
    Logger logger = LoggerFactory.getLogger(EventController.class.getName());

    // Path where uploaded images will be stored
    private static final String UPLOAD_DIR = "src/main/java/be/uantwerpen/fti/se/backend/uploads/";

    // GET all events with appropriate security roles
    @GetMapping
    public List<EventGetDto> getEvents() {
        // Log the incoming request
        logger.info("GET: /events");

        // Retrieve all events from the service, map them to EventGetDto, and return as a list
        return ((List<Event>) eventService.getAllEvents())
                .stream()
                .map(event -> modelMapper.map(event, EventGetDto.class)) // Convert Event to EventGetDto using ModelMapper
                .collect(Collectors.toList()); // Collect all mapped events into a list and return
    }

    // GET an event by ID
    @GetMapping("/{id}")
    public EventGetDto getEventById(@PathVariable Long id) {
        // Log the request for retrieving an event by ID
        logger.info("GET: /events/" + id);

        // Fetch the event using the eventService
        Event event = eventService.getEventById(id);

        // Return the event details mapped to an EventGetDto
        return modelMapper.map(event, EventGetDto.class);
    }

    // POST: Update an existing event by ID using EventEditDTO
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_events')") // Ensure the user has 'manage_events' authority
    public void updateEvent(@PathVariable Long id, @RequestBody EventEditDto eventEditDTO) {
        // Log the update request
        logger.info("POST: /events/" + id);

        // Retrieve the existing event using the provided ID
        Event existingEvent = eventService.getEventById(id);

        // Update the event's information using the EventEditDto
        eventService.updateEventInformation(existingEvent, eventEditDTO);
    }
    @PutMapping("/join/{id}")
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
        } catch (Exception e) {
            // Log the error for debugging purposes
            logger.error("Error joining event: " + e.getMessage(), e);
            // Return a 500 status with a generic error message
            return  ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while processing the request");
        }
    }

    // POST: Create a new event using EventEditDTO
    @PostMapping()
    @PreAuthorize("hasAuthority('manage_events')") // Ensure the user has 'manage_events' authority
    public void createEvent(@RequestBody EventEditDto eventEditDTO) {
        // Log the creation request
        logger.info("PUT: /events/new");

        // Create a new Event entity
        Event newEvent = new Event();

        // Populate the new event with data from the EventEditDto
        eventService.updateEventInformation(newEvent, eventEditDTO);
    }

    // DELETE: Delete an event by its ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_events')") // Ensure the user has 'manage_events' authority
    public void deleteEvent(@PathVariable Long id) {
        // Log the delete request
        logger.info("DELETE: /events/" + id);

        // Call the service to delete the event by its ID
        eventService.deleteEvent(id);
    }

    // POST: Upload an event picture (MultipartFile)
    @PostMapping("/uploadPicture")
    public String uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        // Check if the file is empty and return an error message if so
        if (file.isEmpty()) {
            return "File is empty";
        }

        // Create the upload directory if it doesn't exist
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs(); // Create the directory structure if it doesn't exist
        }

        // Define the full path where the file will be saved
        String filePath = UPLOAD_DIR + file.getOriginalFilename();
        Path path = Paths.get(filePath);

        // Save the file to the specified location on the server
        Files.write(path, file.getBytes());

        // Return the original filename as the response (for further processing, e.g., saving to database)
        return file.getOriginalFilename();
    }

    // Exception handling method for validation errors
    @ResponseStatus(HttpStatus.BAD_REQUEST) // Return a 400 Bad Request status for validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class) // Handle MethodArgumentNotValidException (validation errors)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Create a map to store the validation error messages
        Map<String, String> errors = new HashMap<>();

        // Iterate over all validation errors
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            // Extract the field name and the error message
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();

            // Add the error message to the map with the field name as the key
            errors.put(fieldName, errorMessage);
        });

        // Return the map containing all validation errors
        return errors;
    }
}
