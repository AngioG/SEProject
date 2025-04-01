package be.uantwerpen.fti.se.backend.model.events.dto;

// Import necessary validation annotations for constraints
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter // Lombok annotation to automatically generate getter methods
@Setter // Lombok annotation to automatically generate setter methods
public class EventEditDto {

    // Event ID, used to identify the event
    private long id;

    // URL of the cover picture for the event
    private ImageData coverPicture;

    // Event name, must not be blank (validation)
    @NotNull(message = "Event name is required")
    private String name;

    // Event description, must not be blank (validation)
    @NotNull(message = "Event description is required")
    private String description;

    // Event location, must not be blank (validation)
    @NotNull(message = "Event location is required")
    private String location;

    // Event duration, must not be null (validation). Duration is in milliseconds
    @Min(value = 1, message = "Event duration must be greater than 0")
    private long duration;  // Duration in milliseconds (e.g., 3600000 for 1 hour)

    // Set of participants (users) who are attending the event
    private Set<User> participants;

    // Event date, must not be null (validation)
    @NotNull(message = "Event date is required")
    private LocalDateTime date;

    // Default constructor
    public EventEditDto() {
    }
}
