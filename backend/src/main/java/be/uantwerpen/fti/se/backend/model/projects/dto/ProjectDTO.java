package be.uantwerpen.fti.se.backend.model.projects.dto;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.users.User;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ProjectDTO
{
    private Long id;
    private String name;
    private String description;
    private Status status;
    private Set<User> contributors;
    private String imageName;

    // Makes sure we return the image name, and not the whole image
    public ProjectDTO(Project project)
    {
        this.id = project.getId();
        this.name = project.getName();
        this.description = project.getDescription();
        this.status = project.getStatus();
        this.contributors = project.getContributors();
        this.imageName = (project.getImage() != null) ? project.getImage().getName() : null;
    }
}
