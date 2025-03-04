package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventGetDto;
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.service.EventService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.logging.Logger;

@RestController
@RequestMapping("/events")
public class EventController {

    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private EventService eventService;

    private final ModelMapper modelMapper = new ModelMapper();

    Logger logger = Logger.getLogger(EventController.class.getName());

    // GET all events with appropriate security roles
    @GetMapping
    //@PreAuthorize("hasAuthority('admin_read')")
    public List<EventGetDto> getEvents() {
        logger.info("GET: /events");
        return ((List<Event>) eventRepository.findAll())
                .stream()
                .map(event -> modelMapper.map(event, EventGetDto.class))
                .collect(Collectors.toList());
    }

    // GET an event by ID
    @GetMapping("/{id}")
    //@PreAuthorize("hasAuthority('admin_read')")
    public EventGetDto getEventById(@PathVariable Long id) {
        logger.info("GET: /events/" + id);
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        return modelMapper.map(event, EventGetDto.class);
    }

    // POST: Update an event by ID (using EventEditDTO)
    @PostMapping("/{id}")
    //@PreAuthorize("hasAuthority('admin_write')")
    public void updateEvent(@PathVariable Long id, @RequestBody EventEditDto eventEditDTO) {
        logger.info("POST: /events/" + id);
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        eventRepository.save(eventService.updateEventInformation(existingEvent, eventEditDTO));
    }

    // PUT: Create a new event (using EventEditDTO)
    @PutMapping("/new")
    //@PreAuthorize("hasAuthority('admin_write')")
    public void createEvent(@RequestBody EventEditDto eventEditDTO) {
        logger.info("PUT: /events/new");
        Event newEvent = new Event();
        eventRepository.save(eventService.updateEventInformation(newEvent, eventEditDTO));
    }

    // DELETE: Delete an event by ID
    @DeleteMapping("/{id}")
    //@PreAuthorize("hasAuthority('admin_write')")
    public void deleteEvent(@PathVariable Long id) {
        logger.info("DELETE: /events/" + id);
        if (eventRepository.findById(id).isPresent()) {
            eventRepository.deleteById(id);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event does not exist");
        }
    }

    // Exception handling for validation errors
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return errors;
    }
}