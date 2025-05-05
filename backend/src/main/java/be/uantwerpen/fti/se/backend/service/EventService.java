package be.uantwerpen.fti.se.backend.service;

// Import necessary classes and dependencies

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.dto.EventCreateDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.events.dto.EventUpdateAPIDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.time.ZoneId;

@Service // Marks this class as a service component in Spring
public class EventService {

    // Injecting the EventRepository to interact with the database
    @Autowired
    private EventRepository eventRepository;
    @Autowired
    private UserRepository userRepository;

    Logger logger = LoggerFactory.getLogger(EventService.class.getName());

    /**
     * Method to update the information of an existing event.
     *
     * @param oldEvent The existing event that will be updated.
     * @param newEvent The new event data coming from the EventEditDto.
     * @return The updated event after saving to the repository.
     */
    public Event updateEventInformation(Event oldEvent, EventEditDto newEvent) {
        // Validate the new event data before updating
        if ((newEvent.getName() == null || newEvent.getName().isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event name cannot be null or empty");
        }
        if (newEvent.getStartTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event start time cannot be null");
        }
        if (newEvent.getEndTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event end time cannot be null");
        }
        if (newEvent.getLocation() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location cannot be null");
        }
        if (newEvent.getDescription() == null || newEvent.getDescription().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event description cannot be null or empty");
        }

        // Update event fields if new data is provided
        oldEvent.setTitle(newEvent.getName());
        oldEvent.setDescription(newEvent.getDescription());
        oldEvent.setStartTime(newEvent.getStartTime());
        oldEvent.setEndTime(newEvent.getEndTime());
        oldEvent.setLocation(newEvent.getLocation());
        if (newEvent.getParticipants() != null) {
            oldEvent.setParticipants(newEvent.getParticipants());
        }
        // Save the updated event to the repository and return the saved event
        return eventRepository.save(oldEvent);
    }

    /**
     * Method to delete an event by its ID.
     *
     * @param id The ID of the event to be deleted.
     * @return true if the event was deleted successfully, false otherwise.
     */
    public boolean deleteEvent(Long id) {
        // Check if the event with the given ID exists in the repository
        if (eventRepository.existsById(id)) {
            eventRepository.deleteById(id); // Delete the event from the repository
            return true; // Return true if deletion was successful
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + id);
        }
    }

    /**
     * Method to retrieve all events.
     *
     * @return A list of all events from the repository.
     */
    public List<Event> getAllEvents() {
        return eventRepository.findAll(); // Fetch all events from the repository
    }

    /**
     * Method to retrieve an event by its ID.
     *
     * @param id The ID of the event to retrieve.
     * @return The event object if found, otherwise throws an exception.
     * @throws IllegalArgumentException if the event with the specified ID is not found.
     */
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));
        // Throws an exception if event with the provided ID doesn't exist
    }
    // Method to update an event
    public void addParticipant(Long id, User user) {

        // Find the event by ID
        Optional<Event> existingEventOpt = eventRepository.findById(id);
        logger.info("Found event");

        if (existingEventOpt.isPresent()) {
            // Get the existing event
            Event existingEvent = existingEventOpt.get();
            // Update the event details
            existingEvent.addParticipant(user);
            logger.info("Added the participant to the existing event");
            // Save the updated event
            eventRepository.save(existingEvent);
            logger.info("Saved event");
        } else {
            // Handle the case where the event is not found (optional)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + id);
        }
    }
    public void removeParticipant(Long id, User user) {

        // Find the event by ID
        Optional<Event> existingEventOpt = eventRepository.findById(id);
        logger.info("Found event");

        if (existingEventOpt.isPresent()) {
            // Get the existing event
            Event existingEvent = existingEventOpt.get();
            // Update the event details
            if(existingEvent.getParticipants().contains(user)){
                existingEvent.removeParticipant(user);
            }
            else{
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not a participant of the event");
            }
            logger.info("removed the participant from the existing event");
            // Save the updated event
            eventRepository.save(existingEvent);
            logger.info("Saved event");
        } else {
            // Handle the case where the event is not found (optional)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + id);
        }
    }
    public List<Event> searchByStartAndEndDate(String startDateIso, String endDateIso){
        LocalDateTime startDate;
        LocalDateTime endDate;


        try {
            startDate = ZonedDateTime.parse(startDateIso).toLocalDateTime();
            endDate = ZonedDateTime.parse(endDateIso).toLocalDateTime();
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date format. Expected ISO 8601.");
        }
        return eventRepository.findEventsOverlapping(startDate,endDate);
    }
    public Set<User> mapAttendeeStringsToUsers(List<String> attendeeStrings) {
        Set<User> users = new HashSet<>();

        for (int i = 0; i < attendeeStrings.size(); i += 2) {
            String attendee = attendeeStrings.get(i); // Get the username (skip ID at i+1)
            // Split by space (or customize this if you use other separators)
            String[] parts = attendee.split(" ");
            if (parts.length > 0) {
                String firstName = parts[0];
                userRepository.findUserByFirstName(firstName).ifPresentOrElse(
                        users::add,
                        () -> {
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                    "User with first name '" + firstName + "' not found.");
                        }
                );
            }
        }
        return users;
    }
    public Event createNewEvent(EventCreateDto eventCreateDto){
        Event newEvent = new Event();
        checkIfNullOrEmpty(eventCreateDto.getTitle(), eventCreateDto.getStartTime(), eventCreateDto.getEndTime());
        if (eventCreateDto.getLocation() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location cannot be null");
        }
        if (eventCreateDto.getDescription() == null || eventCreateDto.getDescription().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event description cannot be null or empty");
        }
        newEvent.setTitle(eventCreateDto.getTitle());
        newEvent.setDescription(eventCreateDto.getDescription());
        ZonedDateTime zonedStartTime = ZonedDateTime.parse(eventCreateDto.getStartTime());
        ZonedDateTime zonedEndTime = ZonedDateTime.parse(eventCreateDto.getEndTime());
        LocalDateTime localStartTime;
        LocalDateTime localEndTime;
        if(eventCreateDto.getTimeZone() == null || eventCreateDto.getTimeZone().isEmpty()){
            localStartTime = zonedStartTime.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
            localEndTime = zonedEndTime.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        }else{
            newEvent.setTimeZone(eventCreateDto.getTimeZone());
            localStartTime = zonedStartTime.withZoneSameInstant(ZoneId.of(eventCreateDto.getTimeZone())).toLocalDateTime();
            localEndTime = zonedEndTime.withZoneSameInstant(ZoneId.of(eventCreateDto.getTimeZone())).toLocalDateTime();
        }
        if (localEndTime.isBefore(localStartTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time cannot be before start time.");
        }
        newEvent.setStartTime(localStartTime);
        newEvent.setEndTime(localEndTime);
        newEvent.setLocation(eventCreateDto.getLocation());
        if(eventCreateDto.getOrganizer() != null){
            newEvent.setOrganizer(eventCreateDto.getOrganizer());
        }
        if (eventCreateDto.getAttendees() != null) {
            Set<User> participants = mapAttendeeStringsToUsers(eventCreateDto.getAttendees());
            newEvent.setParticipants(participants);
        }
        if (eventCreateDto.getStatus() != null){
            newEvent.setStatus(eventCreateDto.getStatus());
        }
        eventRepository.save(newEvent);
        return newEvent;
    }
    public void updateEventForAPI(Event event, EventUpdateAPIDto updateAPIDto){
        checkIfNullOrEmpty(updateAPIDto.getTitle(), updateAPIDto.getStartTime(), updateAPIDto.getEndTime());
        event.setStatus(updateAPIDto.getStatus());
        event.setTitle(updateAPIDto.getTitle());
        String startTimeIso = updateAPIDto.getStartTime();
        String endTimeIso = updateAPIDto.getEndTime();
        ZonedDateTime zonedStartTime = ZonedDateTime.parse(startTimeIso);
        ZonedDateTime zonedEndTime = ZonedDateTime.parse(endTimeIso);
        LocalDateTime localStartTime = zonedStartTime.withZoneSameInstant(ZoneId.of(event.getTimeZone())).toLocalDateTime();
        LocalDateTime localEndTime = zonedEndTime.withZoneSameInstant(ZoneId.of(event.getTimeZone())).toLocalDateTime();
        event.setStartTime(localStartTime);
        event.setStartTime(localEndTime);
        eventRepository.save(event);
    }

    public void checkIfNullOrEmpty(String title, String startTime, String endTime) {
        if ((title == null || title.isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event name cannot be null or empty");
        }
        if (startTime == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event start date cannot be null");
        }
        if (endTime == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event end date cannot be null");
        }
    }
    public List<String> generateAttendeesForAPI(Event event){
        Set<User> participants = event.getParticipants();
        List<String> attendees = new ArrayList<>();
        String name;
        String id;
        for(User participant: participants){
            name = participant.getFirstName() + " " + participant.getLastName();
            id  = Long.toString(participant.getId());
            attendees.add(name);
            attendees.add(id);
        }
        return attendees;
    }

}
