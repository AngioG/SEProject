package be.uantwerpen.fti.se.backend.model.events.dto;

import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class EventUpdateAPIDto {
    private String title;
    private String startTime;
    private String endTime;
    private EventStatus status;
    public EventUpdateAPIDto(){
    }
}
