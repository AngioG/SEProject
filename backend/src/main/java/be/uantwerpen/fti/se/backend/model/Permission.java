package be.uantwerpen.fti.se.backend.model;

import be.uantwerpen.fti.se.backend.model.DTOs.PermissionEditDTO;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import org.springframework.validation.annotation.Validated;

@Getter
@Entity
@Validated
@Table(name = "\"permissions\"")
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column
    @NotBlank
    private String name;

    @Column
    private String description;

    public Permission() {
    }

    public Permission(String name, String desc) {
        this.name = name;
        this.description = desc;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
