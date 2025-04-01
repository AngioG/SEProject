package be.uantwerpen.fti.se.backend.model.projects;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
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

    @OneToOne(cascade = CascadeType.ALL) // Image gets deleted if project is deleted
    @JoinColumn(name = "image_id", referencedColumnName = "id", nullable = true)
    private ImageData image;


    @ManyToMany
    @JoinTable(
            name = "project_contributors", // The join table
            joinColumns = @JoinColumn(name = "project_id"), // Links to Project
            inverseJoinColumns = @JoinColumn(name = "user_id") // Links to User
    )
    private Set<User> contributors;

    public Project(String name, String description, Status status, Set<User> contributors)
    {
        this.name = name;
        this.description = description;
        this.status = status;
        this.contributors = contributors;
    }

    public Project() {
    }

}
