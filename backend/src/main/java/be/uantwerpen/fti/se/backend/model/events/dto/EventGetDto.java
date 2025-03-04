package be.uantwerpen.fti.se.backend.model.events.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class EventGetDto {
    private String name;
    private String description;
    private String location;
    private long duration;
    private List<String> participants;
    private byte[] coverPicture;

    public EventGetDto() {
    }
}


