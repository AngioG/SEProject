package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectService projectService;

    // Endpoint to create a new project
    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> createProject(@RequestBody Project project) {
        try {
            projectService.createProject(project);
            return ResponseEntity.status(HttpStatus.CREATED).body("Project created successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to create project");
        }
    }

    // Endpoint to get all projects (admin use only)
    @GetMapping("/allProjects")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<Iterable<Project>> getAllProjects() {
        try {
            Iterable<Project> projects = projectRepository.findAll();
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Endpoint to get the user's own projects
    @GetMapping("/myProjects")
    public ResponseEntity<Iterable<Project>> getMyProjects() {
        try {
            Iterable<Project> projects = projectService.getMyProjects();
            return ResponseEntity.ok(projects);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // Endpoint to get a project by ID
    @GetMapping("/{id}")
    @PreAuthorize("@projectService.hasAccessToProject(#id)")
    public ResponseEntity<?> getProject(@PathVariable long id) {
        try {
            Project project = projectRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
            return ResponseEntity.ok(project);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to fetch project");
        }
    }

    // Endpoint to update a project by ID
    @PostMapping("/{id}")
    @PreAuthorize("@projectService.hasAccessToProject(#id)")
    public ResponseEntity<?> updateProject(@PathVariable long id, @RequestBody Project project) {
        try {
            projectService.updateProject(id, project);
            return ResponseEntity.ok("Project updated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to update project");
        }
    }

    // Endpoint to delete a project by ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> deleteProject(@PathVariable long id) {
        try {
            projectService.deleteProject(id);
            return ResponseEntity.ok("Project deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Project not found");
        }
    }
}
