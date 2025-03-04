package be.uantwerpen.fti.se.backend.model.projects;

import be.uantwerpen.fti.se.backend.model.users.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Set;

@Setter
@Getter
@Entity
public class Project
{
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column
    private String name;

    @Column
    private String description;

    @Column
    private Status status;

    @Column(name = "date_created", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime dateCreated;

    @Column(name = "updated_on")
    @UpdateTimestamp
    private LocalDateTime dateModified;

    // TODO private list of images (database)

    @Transient // TODO Change later back to entity!
    private Set<User> contributors;

    public Project(String name, String description, Status status)
    {
        this.name = name;
        this.description = description;
        this.status = status;
    }

    public Project() {
    }

}
