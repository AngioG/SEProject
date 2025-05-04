package be.uantwerpen.fti.se.backend.model.events;

// Import necessary classes for JPA, Lombok, and other dependencies
import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.*;

// Marks this class as a JPA entity to be mapped to a database table
@Entity
@Getter // Lombok annotation to automatically generate getter methods for all fields
@Setter // Lombok annotation to automatically generate setter methods for all fields
@Table(name = "\"events\"") // Specifies the name of the table in the database
public class Event {

    // Default constant values for an event
    private static final String DEFAULT_NAME = "default";  // Default name for the event
    private static final String DEFAULT_DESCRIPTION = "default";  // Default description for the event
    private static final LocalDateTime DEFAULT_STARTTIME = null; // Default date for the event (an arbitrary past date)
    private static final LocalDateTime DEFAULT_ENDTIME = null;  // Default date for the event (an arbitrary past date)
    private static final String DEFAULT_LOCATION = "default";  // Default location for the event
    private static final ImageData DEFAULT_COVERPICTURE = null;  // Default URL for cover picture (empty by default)
    private static final Set<User> DEFAULT_PARTICIPANTS = new HashSet<User>();  // Default empty set of participants
    private static final String DEFAULT_TIMEZONE = "UTC";
    private static final String DEFAULT_ORGANIZER = "default";
    private static final EventStatus DEFAULT_STATUS = EventStatus.planned;

    @jakarta.persistence.Id  // JPA annotation specifying this field as the primary key
    @Id  // Spring Data annotation to mark this field as the entity's ID
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Specifies the strategy to generate primary key values
    private long id;  // The event's unique identifier (primary key)

    @Column  // Specifies the column for the event name in the database
    private String title;

    @Column  // Specifies the column for the event description in the database
    private String description;

    @Column  // Specifies the column for the event date in the database
    private LocalDateTime startTime; // Start time of the event

    @Column  // Specifies the column for the event duration in the database
    private LocalDateTime endTime;  // End time of the event

    @Column  // Specifies the column for the event location in the database
    private String location;

    @OneToOne(cascade = CascadeType.ALL) // Image gets deleted if project is deleted
    @JoinColumn(name = "image_id", referencedColumnName = "id")
    private ImageData coverPicture;

    @Column  // Specifies the column for the event participants in the database
    @ManyToMany  // Specifies a many-to-many relationship with the User entity (users participating in the event)
    private Set<User> participants;  // A set of users participating in the event

    @Column
    private String organizer; // The organizer of the event

    @Column
    private String timeZone; // The timezone of the event

    @Setter
    @Getter
    @Column
    private EventStatus status;

    // Default constructor for creating an Event object with default values
    public Event() {
        this.title = DEFAULT_NAME;  // Set default name
        this.description = DEFAULT_DESCRIPTION;  // Set default description
        this.startTime = DEFAULT_STARTTIME;  // Set default start time
        this.endTime = DEFAULT_ENDTIME;  // Set default end time
        this.location = DEFAULT_LOCATION;  // Set default location
        this.coverPicture = DEFAULT_COVERPICTURE;  // Set default cover picture URL
        this.participants = DEFAULT_PARTICIPANTS;  // Set default empty participants set
        this.organizer = DEFAULT_ORGANIZER;
        this.timeZone = DEFAULT_TIMEZONE;
        this.status = DEFAULT_STATUS;
    }

    // Constructor to initialize an event with specific values
    public Event(String title, String description, LocalDateTime startTime, LocalDateTime endTime, String location, ImageData coverPicture, Set<User> participants) {
        this.title = title;  // Set the event name
        this.description = description;  // Set the event description
        this.startTime = startTime;  // Set the event start time
        this.endTime = endTime;  // Set the event end time
        this.location = location;  // Set the event location
        this.coverPicture = coverPicture;  // Set the event's cover picture URL
        this.participants = participants;  // Set the set of participants for the event
    }

    // Setter for the event ID
    public void setId(Long id) {
        this.id = id;
    }

    // Getter for the event ID
    public Long getId() {
        return id;
    }
    public void addParticipant(User user) {this.participants.add(user);}
    public void removeParticipant(User user) {this.participants.remove(user);}

}
