package be.uantwerpen.fti.se.backend.model.events.dto;

// Importing necessary classes, including the User class and Lombok annotations
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.users.User;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter // Lombok annotation to automatically generate getter methods for all fields
@Setter // Lombok annotation to automatically generate setter methods for all fields
public class EventGetDto {

    // Event ID, uniquely identifies the event
    private long id;

    // Event name
    private String name;

    // Event description providing details about the event
    private String description;

    // Event location (e.g., venue, address)
    private String location;

    // Event date and time using LocalDateTime (date and time of the event)
    private LocalDateTime endTime;

    // Event date and time using LocalDateTime (date and time of the event)
    private LocalDateTime startTime;

    // Set of participants (users) attending the event
    private Set<User> participants;

    // URL for the event's cover picture (image associated with the event)
    private String coverPictureName;

    public EventGetDto(Event event) {
        this.id = event.getId();
        this.name = event.getTitle();
        this.description = event.getDescription();
        this.location = event.getLocation();
        this.endTime = event.getEndTime();
        this.startTime = event.getStartTime();
        this.participants = event.getParticipants();
        this.coverPictureName = (event.getCoverPicture() != null) ? event.getCoverPicture().getName() : null;
    }
}
