package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.projects.Status;
import be.uantwerpen.fti.se.backend.model.projects.dto.ProjectDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class CalendarProjectsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectService projectService;

    @MockBean
    private ProjectRepository projectRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Project new_project;
    private User user;

    @BeforeEach
    void setup() {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        // Create project
        new_project = new Project();
        new_project.setId(1L);
        new_project.setName("Test Project");
        new_project.setDescription("Test Description");
        new_project.setDateCreated(LocalDateTime.now());
        new_project.setDateModified(LocalDateTime.now());
        new_project.setStatus(Status.Active);
        new_project.setContributors(new HashSet<>());

        // Mock repository and service
        Mockito.when(projectRepository.findById(1L)).thenReturn(Optional.of(new_project));
        Mockito.when(projectService.getMyProjects(1L)).thenReturn(Collections.singletonList(new_project));
        Mockito.when(projectService.getContributors(new_project)).thenReturn(Collections.singletonList(user));

        // Set authentication manually
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_projects")
        );
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void testGetProjects() throws Exception {
        mockMvc.perform(get("/api/v1/calendar/projects")
                        .param("userID", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects[0].name").value("Test Project"))
                .andExpect(jsonPath("$.projects[0].description").value("Test Description"));
    }

    @Test
    void testCreateProject() throws Exception {
        ProjectDTO projectDTO = new ProjectDTO(new_project);
        projectDTO.setName("New Project");
        projectDTO.setDescription("New Project Description");
        projectDTO.setStatus(Status.Active);

        // Mock the createProject method to add the project with correct id to the repository
        doAnswer(invocation -> {
            Project projectArg = invocation.getArgument(0);
            projectArg.setId(1L);  // simulate persistence by setting an ID
            return null;  // because the method returns void
        }).when(projectService).createProject(any(), any());

        mockMvc.perform(post("/api/v1/calendar/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.message").value("Project created successfully."));
    }

    @Test
    void testUpdateProject() throws Exception {
        ProjectDTO projectDTO = new ProjectDTO(new_project);
        projectDTO.setName("Updated Project");
        projectDTO.setDescription("Updated Project Description");
        projectDTO.setStatus(Status.Active);

        mockMvc.perform(put("/api/v1/calendar/projects/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Project updated successfully."));
    }

    @Test
    void testDeleteProject() throws Exception {

        mockMvc.perform(delete("/api/v1/calendar/projects/1"))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.message").value("Project deleted successfully."));
    }

    @Test
    void testGetProjectDetails() throws Exception {
        new_project.setId(1L);
        projectRepository.save(new_project);
        mockMvc.perform(get("/api/v1/calendar/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Project"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.status").value("Active"))
                .andExpect(jsonPath("$.participants[0]").value("Test User"));
    }

    // Edge Case Tests

    @Test
    void testGetProjects_InvalidUserId() throws Exception {
        mockMvc.perform(get("/api/v1/calendar/projects")
                        .param("userID", "999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projects").isEmpty());
    }

    @Test
    void testUpdateProject_NotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Project does not exist"))
                .when(projectService).updateProject(eq(999L), any(), any());
        ProjectDTO projectDTO = new ProjectDTO(new_project);
        projectDTO.setName("Updated Project");
        projectDTO.setDescription("Updated Project Description");

        mockMvc.perform(put("/api/v1/calendar/projects/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projectDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project does not exist"));
    }

    @Test
    void testDeleteProject_NotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Project does not exist"))
                .when(projectService).deleteProject(999L);
        mockMvc.perform(delete("/api/v1/calendar/projects/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Project does not exist"));
    }
}

