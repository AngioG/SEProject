package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.projects.dto.ProjectDTO;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;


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
    public void createProject(@RequestPart("project") Project project, @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException
    {
        projectService.createProject(project, imageFile);
    }

    @GetMapping()
    public Iterable<Project> getAllProjects()
    {
        return projectRepository.findAll();
    }

    @GetMapping("/user/{id}")
    public Iterable<Project> getMyProjects(@PathVariable long id)
    {
        return projectService.getMyProjects(id);
    }

    @GetMapping("/{id}")
    public ProjectDTO getProject(@PathVariable long id)
    {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        return new ProjectDTO(project);
    }

    @PostMapping("/{id}")
    @PreAuthorize("@projectService.hasAccessToProject(#id)")
    public void updateProject(@PathVariable long id, @RequestPart("project") Project project, @RequestPart(value = "image", required = false) MultipartFile imageFile) throws IOException
    {
        projectService.updateProject(id, project, imageFile);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_projects')")
    public void deleteProject(@PathVariable long id)
    {
        projectService.deleteProject(id);
    }
}
