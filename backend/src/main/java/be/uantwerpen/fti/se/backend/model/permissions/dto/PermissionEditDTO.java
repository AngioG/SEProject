package be.uantwerpen.fti.se.backend.model.permissions.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PermissionEditDTO {
    private String name;

    private String description;

    public PermissionEditDTO() {}

    public PermissionEditDTO(String name, String desc) {
        this.name = name;
        this.description = desc;
    }

}
