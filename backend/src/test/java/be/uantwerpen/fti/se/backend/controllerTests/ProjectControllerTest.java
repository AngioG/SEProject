package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import be.uantwerpen.fti.se.backend.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc(addFilters = false)
@SpringBootTest
public class ProjectControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectRepository projectRepository;
    @MockBean
    private ProjectService projectService;

    ObjectMapper objectMapper = new ObjectMapper();

    private Project project;

    private User user;
    @Autowired
    private UserService userService;

    @BeforeEach
    void setup() throws ServletException, IOException {
        clearInvocations(projectRepository);
        clearInvocations(projectService);

        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        project = new Project();
        project.setId(1L);
        project.setName("Test Project");
    }

    @Test
    public void testNew() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_projects"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(put("/projects/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Project())))
                .andExpect(status().isOk());

        verify(projectService, times(1)).createProject(any());
    }

    @Test
    public void testGetAll() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_projects"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/projects").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(projectRepository, times(1)).findAll();
    }

    @Test
    public void testUsers() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_projects"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/projects/user/" + user.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(projectService, times(1)).getMyProjects(user.getId());
    }

    @Test
    public void testGetProject() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_projects"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(projectRepository.findById(2L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/" + project.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(project.getName()))
                .andExpect(jsonPath("$.id").value(project.getId()));

        mockMvc.perform(get("/projects/2").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(projectRepository, times(1)).findById(1L);
        verify(projectRepository, times(1)).findById(2L);
    }

    @Test
    public void testUpdate() throws Exception {
        when(projectService.hasAccessToProject(project.getId())).thenReturn(true);
        when(projectService.hasAccessToProject(2L)).thenReturn(false);

        mockMvc.perform(post("/projects/"+project.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Project())))
                .andExpect(status().isOk());
        assertThrows(Exception.class, () -> {
            mockMvc.perform(post("/projects/2")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new Project())));});

        verify(projectService, times(1)).hasAccessToProject(project.getId());
        verify(projectService, times(1)).hasAccessToProject(2L);
        verify(projectService, times(1)).updateProject(eq(project.getId()), any());
    }

    @Test
    public void testDelete() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_projects"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/projects/"+project.getId()))
                .andExpect(status().isOk());

        verify(projectService, times(1)).deleteProject(eq(project.getId()));
    }

}
