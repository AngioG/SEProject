package be.uantwerpen.fti.se.backend.model.permissions;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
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
}
