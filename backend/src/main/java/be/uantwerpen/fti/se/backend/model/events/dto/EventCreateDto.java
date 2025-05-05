package be.uantwerpen.fti.se.backend.model.events.dto;

import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
@Getter
@Setter
public class EventCreateDto {
    private String title;
    private String description;
    private String startTime;
    private String endTime;
    private String timeZone;
    private String location;
    private String organizer;
    private List<String> attendees;
    private EventStatus status;
    public EventCreateDto(){
    }
}
