package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/projects")
public class ProjectController
{
    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectService projectService;

    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_projects')")
    public void createProject(@RequestBody Project project)
    {
        projectService.createProject(project);
    }

    @GetMapping()
    @PreAuthorize("hasAuthority('see_projects')")
    public Iterable<Project> getAllProjects()
    {
        return projectRepository.findAll();
    }

    @GetMapping("/user/{id}")
    @PreAuthorize("hasAuthority('see_projects')")
    public Iterable<Project> getMyProjects(@PathVariable long id)
    {
        return projectService.getMyProjects(id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('see_projects')")
    public Project getProject(@PathVariable long id)
    {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    @PostMapping("/{id}")
    @PreAuthorize("@projectService.hasAccessToProject(#id)")
    public void updateProject(@PathVariable long id, @RequestBody Project project)
    {
        projectService.updateProject(id, project);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_projects')")
    public void deleteProject(@PathVariable long id)
    {
        projectService.deleteProject(id);
    }
}
