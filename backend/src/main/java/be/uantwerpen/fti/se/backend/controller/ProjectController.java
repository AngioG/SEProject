package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.Permission;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RestController
@RequestMapping("/projects")
public class ProjectController
{
    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    private String prefix_permission = "project_";

    @PutMapping("/new")
    public void createProject(@RequestBody Project project)
    {
        // TODO: Only for admin?
        if (!projectRepository.existsByName(project.getName())) // Prevents projects with the same name, so permissions are unique
        {
            // Add permission to all users bound to the project (+ administrator)
            Permission permission = new Permission(prefix_permission + project.getName(), "Project permission");
            permissionRepository.save(permission);

            // Add permission to all users
            // TODO : Check if when changing project name, if these permissions of the user changes as well
            // for (User u : project.getContributors())
                // u.AddPermission(permission);

            // Save project to database
            projectRepository.save(project);
        }
        else
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project name already exists");
    }

    @GetMapping
    public Iterable<Project> getAllProjects()
    {
        // TODO: only Admin
        return projectRepository.findAll();
    }

    @GetMapping("/myProjects")
    public Iterable<Project> getMyProjects()
    {
        // TODO: find all projects of specific user
        return null;
    }

    @GetMapping("/{id}")
    public Project getProject(@PathVariable long id)
    {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    @PostMapping("/{id}")
    public void updateProject(@PathVariable long id, @RequestBody Project project)
    {
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        Permission existingPermission = permissionRepository.findByName(prefix_permission + existingProject.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission not found"));

        // Change permission name
        existingPermission.setName(prefix_permission + project.getName());
        permissionRepository.save(existingPermission);

        // Change project name
        existingProject.setName(project.getName());
        existingProject.setDescription(project.getDescription());
        existingProject.setStatus(project.getStatus());
        projectRepository.save(existingProject);
    }

    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable long id)
    {
        // TODO: Only admin?
        if(projectRepository.existsById(id))
            projectRepository.deleteById(id);
        else
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project does not exist");
    }
}
