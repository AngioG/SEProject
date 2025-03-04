package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.events.dto.EventEditDto;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
@Service
public class EventService {
    @Autowired
    private EventRepository eventRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    /**
     * Method to update the event information.
     * @param oldEvent the existing event to be updated.
     * @param newEvent the data from the EventEditDto that should update the event.
     * @return the updated event.
     */
    public Event updateEventInformation(Event oldEvent, EventEditDto newEvent) {
        if (newEvent.getName() != null) {
            oldEvent.setName(newEvent.getName());
        }
        if (newEvent.getDescription() != null) {
            oldEvent.setDescription(newEvent.getDescription());
        }
        if (newEvent.getDate() != null) {
            oldEvent.setDate(newEvent.getDate());
        }
        if (newEvent.getDuration() > 0) {
            oldEvent.setDuration(newEvent.getDuration());
        }
        if (newEvent.getLocation() != null) {
            oldEvent.setLocation(newEvent.getLocation());
        }
        if (newEvent.getCoverPicture() != null) {
            oldEvent.setCoverPicture(newEvent.getCoverPicture());
        }
        if (newEvent.getParticipants() != null) {
            oldEvent.setParticipants(newEvent.getParticipants());
        }
        return oldEvent;
    }
}
