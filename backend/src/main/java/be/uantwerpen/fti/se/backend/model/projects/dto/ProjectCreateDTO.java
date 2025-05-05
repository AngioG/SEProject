package be.uantwerpen.fti.se.backend.model.projects.dto;

import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.users.User;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ProjectCreateDTO {
    private Long id;
    private String name;
    private String description;
    private Status status;
    private List<String> contributors;
    private String imageName;

    public ProjectCreateDTO() {
    }
}
