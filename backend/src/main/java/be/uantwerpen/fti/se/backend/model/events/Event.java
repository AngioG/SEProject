package be.uantwerpen.fti.se.backend.model.events;

// Import necessary classes for JPA, Lombok, and other dependencies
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
    private static final String DEFAULT_NAME = "name";  // Default name for the event
    private static final String DEFAULT_DESCRIPTION = "description";  // Default description for the event
    private static final LocalDateTime DEFAULT_DATE = LocalDateTime.of(1, 1, 1, 0, 0);  // Default date for the event (an arbitrary past date)
    private static final long DEFAULT_DURATION = 0;  // Default duration (in minutes)
    private static final String DEFAULT_LOCATION = "None";  // Default location for the event
    private static final String DEFAULT_COVERPICTURE = "";  // Default URL for cover picture (empty by default)
    private static final Set<User> DEFAULT_PARTICIPANTS = new HashSet<>();  // Default empty set of participants

    @jakarta.persistence.Id  // JPA annotation specifying this field as the primary key
    @Id  // Spring Data annotation to mark this field as the entity's ID
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Specifies the strategy to generate primary key values
    private long id;  // The event's unique identifier (primary key)

    @Column  // Specifies the column for the event name in the database
    private String name;

    @Column  // Specifies the column for the event description in the database
    private String description;

    @Column  // Specifies the column for the event date in the database
    private LocalDateTime date;

    @Column  // Specifies the column for the event duration in the database
    private long duration;  // Duration of the event in minutes

    @Column  // Specifies the column for the event location in the database
    private String location;

    @Column  // Specifies the column for the cover picture URL in the database
    @Lob  // Marks this field as a large object (for storing large text like URLs or descriptions)
    private String coverPictureURL;  // The URL for the event's cover picture (image)

    @Column  // Specifies the column for the event participants in the database
    @ManyToMany  // Specifies a many-to-many relationship with the User entity (users participating in the event)
    private Set<User> participants;  // A set of users participating in the event

    // Default constructor for creating an Event object with default values
    public Event() {
        this.name = DEFAULT_NAME;  // Set default name
        this.description = DEFAULT_DESCRIPTION;  // Set default description
        this.date = DEFAULT_DATE;  // Set default date
        this.duration = DEFAULT_DURATION;  // Set default duration
        this.location = DEFAULT_LOCATION;  // Set default location
        this.coverPictureURL = DEFAULT_COVERPICTURE;  // Set default cover picture URL
        this.participants = DEFAULT_PARTICIPANTS;  // Set default empty participants set
    }

    // Constructor to initialize an event with specific values
    public Event(String name, String description, LocalDateTime date, long duration, String location, String coverPictureURL, Set<User> participants) {
        this.name = name;  // Set the event name
        this.description = description;  // Set the event description
        this.date = date;  // Set the event date
        this.duration = duration;  // Set the event duration
        this.location = location;  // Set the event location
        this.coverPictureURL = coverPictureURL;  // Set the event's cover picture URL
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
