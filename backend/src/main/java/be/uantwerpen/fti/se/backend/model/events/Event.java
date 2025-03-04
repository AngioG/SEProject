package be.uantwerpen.fti.se.backend.model.events;

import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.jdbc.Expectation;
import org.springframework.data.annotation.Id;


import java.util.*;

@Entity
@Getter
@Setter
@Table(name = "\"events\"")
public class Event {
    private static final String DEFAULT_NAME = "name";
    private static final String DEFAULT_DESCRIPTION = "description";
    private static final Date DEFAULT_DATE = new Date();
    private static final long DEFAULT_DURATION = 0;
    private static final String DEFAULT_LOCATION = "None";
    private static final byte[] DEFAULT_COVERPICTURE = null;
    private static final Set<User> DEFAULT_PARTICIPANTS = new HashSet<User>();

    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;  // Primary Key

    @Column
    private String name;
    @Column
    private String description;
    @Column
    private Date date;
    @Column
    private long duration;  // Duration in minutes
    @Column
    private String location;
    @Column
    @Lob
    private byte[] coverPicture;  // Storing image as bytes (BLOB)

    @Column
    @ManyToMany
    private Set<User> participants;  // List of participants (names)

    // Default constructor
    public Event() {
        this.name = DEFAULT_NAME;
        this.description = DEFAULT_DESCRIPTION;
        this.date = DEFAULT_DATE;
        this.duration = DEFAULT_DURATION;
        this.location = DEFAULT_LOCATION;
        this.coverPicture = DEFAULT_COVERPICTURE;
        this.participants = DEFAULT_PARTICIPANTS;
    }

    // Constructor
    public Event(String name, String description, Date date, long duration, String location, byte[] coverPicture, Set<User> participants) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.duration = duration;
        this.location = location;
        this.coverPicture = coverPicture;
        this.participants = participants;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

}
