package be.uantwerpen.fti.se.backend.model.report;

import be.uantwerpen.fti.se.backend.model.events.EventStatus;
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Getter
@Setter
public class EventLog {
    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long eventId;

    private String eventTitle;

    private LocalDateTime eventStartTime;

    private LocalDateTime eventEndTime;

    private int participantsCount;

    private String eventOrganizer;

    private EventStatus eventStatus;

    private LocalDateTime snapshotTime;

    public EventLog(Long eventId, String eventTitle, LocalDateTime eventStartTime, LocalDateTime eventEndTime, int participantsCount, String eventOrganizer, EventStatus eventStatus, LocalDateTime snapshotTime) {
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.eventStartTime = eventStartTime;
        this.eventEndTime = eventEndTime;
        this.participantsCount = participantsCount;
        this.eventOrganizer = eventOrganizer;
        this.eventStatus = eventStatus;
        this.snapshotTime = snapshotTime;
    }

    public EventLog() {
    }
}
