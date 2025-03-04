package be.uantwerpen.fti.se.backend.model.events.dto;

import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class EventEditDto {
    private byte[] coverPicture;
    @NotBlank(message = "Event name is required")
    private String name;

    @NotBlank(message = "Event description is required")
    private String description;

    @NotBlank(message = "Event location is required")
    private String location;

    @NotNull(message = "Event duration is required")
    private long duration;  // Duration in milliseconds

    private Set<User> participants;

    @NotNull(message = "Event date is required")
    private Date date;

    public EventEditDto() {
    }
}

