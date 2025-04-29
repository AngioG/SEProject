package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.projects.dto.ProjectCreateDTO;
import be.uantwerpen.fti.se.backend.model.projects.dto.ProjectDTO;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@RestController
@RequestMapping("/api/v1/calendar/projects")
public class CalendarProjectsController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    private Set<User> constructContributors(List<String> stringContributors){
        Set<User> contributors = new HashSet<>();
        for (String attendee : stringContributors) {
            try {
                Long userId = Long.parseLong(attendee);
                Optional<User> userOptional = userRepository.findById(userId);
                userOptional.ifPresent(contributors::add);
            } catch (NumberFormatException e) {
                // Skip or handle non-numeric IDs like usernames
                System.out.println("Skipping invalid user ID: " + attendee);
            }
        }
        return contributors;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> getProjects(
            @RequestParam Long userID
    ) {
        try {
            if (userID == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userID is required.");
            }
            List<Project> filteredProjects = (List<Project>) projectService.getMyProjects(userID);

            List<Map<String, Object>> projectList = filteredProjects.stream().map(project -> Map.of(
                    "id", project.getId(),
                    "name", project.getName(),
                    "description", project.getDescription(),
                    "DateOfCreation", project.getDateCreated(),
                    "contributors", projectService.getContributors(project),
                    "status", project.getStatus()
            )).toList();

            return ResponseEntity.ok(Map.of("projects", projectList));
        }catch(ResponseStatusException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getReason()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> createProject(@Valid @RequestBody ProjectCreateDTO projectDTO) throws IOException {
        try {
            Set<User> contributors = constructContributors(projectDTO.getContributors());
            Project project = new Project(projectDTO.getName(), projectDTO.getDescription(), projectDTO.getStatus(), contributors);
            projectService.createProject(project, null);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of("id", project.getId(), "message", "Project created successfully.")
            );
        }
        catch(ResponseStatusException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getReason());
        }
    }

    @PutMapping("/{projectId}")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> updateProject(
            @PathVariable Long projectId,
            @RequestBody ProjectCreateDTO updates
    ) throws IOException {
        try {
            Set<User> contributors = constructContributors(updates.getContributors());
            Project newProject = new Project(updates.getName(), updates.getDescription(), updates.getStatus(), contributors);
            projectService.updateProject(projectId, newProject, null);  // <-- Now only via service
            return ResponseEntity.ok(Map.of("message", "Project updated successfully."));
        }catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getReason()));
        }
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> deleteProject(@PathVariable Long projectId) {
        try {
            projectService.deleteProject(projectId);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(
                    Map.of("message", "Project deleted successfully.")
            );
        } catch(ResponseStatusException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getReason()));
        }
    }

    @GetMapping("/{projectId}")
    @PreAuthorize("hasAuthority('manage_projects')")
    public ResponseEntity<?> getProjectDetails(@PathVariable Long projectId) {
        try {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));

            List<User> participants = projectService.getContributors(project);

            return ResponseEntity.ok(
                    Map.of(
                            "id", project.getId(),
                            "name", project.getName(),
                            "description", project.getDescription(),
                            "DateOfCreation", project.getDateCreated().format(DateTimeFormatter.ISO_DATE_TIME),
                            "DateOfModification", project.getDateModified().format(DateTimeFormatter.ISO_DATE_TIME),
                            "participants", participants.stream()
                                    .map(user -> user.getFirstName() + ' ' + user.getLastName()),
                            "status", project.getStatus()
                    )
            );
        }catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getReason()));
        }
    }
}
