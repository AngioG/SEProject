package be.uantwerpen.fti.se.backend.model.DTOs.permissions;

public class PermissionEditDTO {
    private String name;

    private String description;

    public PermissionEditDTO() {}

    public PermissionEditDTO(String name, String desc) {
        this.name = name;
        this.description = desc;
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
