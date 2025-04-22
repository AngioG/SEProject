package be.uantwerpen.fti.se.backend.model.events.dto;

// Import necessary validation annotations for constraints

import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.util.Set;

@Getter // Lombok annotation to automatically generate getter methods
@Setter // Lombok annotation to automatically generate setter methods
public class EventEditDto {

    // Event ID, used to identify the event
    private long id;

    // URL of the cover picture for the event
    private String coverPictureURL;

    // Event name, must not be blank (validation)
    @NotNull(message = "Event name is required")
    private String name;

    // Event description, must not be blank (validation)
    @NotNull(message = "Event description is required")
    private String description;

    // Event location, must not be blank (validation)
    @NotNull(message = "Event location is required")
    private String location;

    // Event start time, must not be null (validation)
    @NotNull(message = "Event start time is required")
    private LocalDateTime startTime;

    // Set of participants (users) who are attending the event
    private Set<User> participants;

    // Event end time, must not be null (validation)
    @NotNull(message = "Event end time is required")
    private LocalDateTime endTime;

    // Default constructor
    public EventEditDto() {
    }
}
