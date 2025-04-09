package be.uantwerpen.fti.se.backend.service;

// Import necessary classes and dependencies

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service // Marks this class as a service component in Spring
public class EventService {

    // Injecting the EventRepository to interact with the database
    @Autowired
    private EventRepository eventRepository;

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
        if (newEvent.getDuration() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event duration must be greater than zero");
        }
        if (newEvent.getDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event date cannot be null");
        }
        if (newEvent.getLocation() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location cannot be null");
        }
        if (newEvent.getDescription() == null || newEvent.getDescription().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Event description cannot be null or empty");
        }

        // Update event fields if new data is provided
        oldEvent.setName(newEvent.getName());
        oldEvent.setDescription(newEvent.getDescription());
        oldEvent.setDate(newEvent.getDate());
        oldEvent.setDuration(newEvent.getDuration());
        oldEvent.setLocation(newEvent.getLocation());
        if (newEvent.getCoverPictureURL() != null) {
            oldEvent.setCoverPictureURL(newEvent.getCoverPictureURL());
        }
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
        }
        return false; // Return false if the event was not found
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
}
