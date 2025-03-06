package be.uantwerpen.fti.se.backend.model;

import be.uantwerpen.fti.se.backend.model.DTOs.PermissionEditDTO;
import jakarta.persistence.*;

@Entity
@Table(name = "\"permissions\"")
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column
    private String name;

    @Column
    private String description;

    public Permission() {
    }

    public Permission(String name, String desc) {
        this.name = name;
        this.description = desc;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
