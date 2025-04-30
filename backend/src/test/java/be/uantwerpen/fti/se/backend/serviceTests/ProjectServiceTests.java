package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ProjectServiceTests
{
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private ProjectService projectService;

    private User testUser;
    private Project testProject;
    private Group testGroup;
    private Permission testPermission;
    private Permission testSeeUserPermission;

    @BeforeEach
    void setup()
    {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("testuser@example.com");

        testProject = new Project();
        testProject.setId(1L);
        testProject.setName("Test Project");
        testProject.setContributors(new HashSet<>(){{add(testUser);}});

        testGroup = new Group("project_Test Project");
        testPermission = new Permission("project_Test Project", "Project permission");
        testSeeUserPermission = new Permission("see_user", "User permission");

    }

    @Test
    void testCreateProject() {
        when(projectRepository.existsByName("Test Project")).thenReturn(false);
        when(groupRepository.save(any(Group.class))).thenReturn(testGroup);
        when(permissionRepository.findByName("see_users_project")).thenReturn(Optional.of(testSeeUserPermission));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));

        projectService.createProject(testProject);

        // Verify that the group, permissions, and project are saved
        verify(groupRepository, times(2)).save(any());
        verify(permissionRepository, times(1)).saveAll(any());
        verify(projectRepository, times(1)).save(any());
    }

    @Test
    void testGetMyProjects()
    {
        List<Project> projectList = new ArrayList<>(){{add(testProject);}};
        when(projectRepository.findByContributorId(1L)).thenReturn(projectList);

        Iterable<Project> projects = projectService.getMyProjects(1L);
        assertNotNull(projects);
        assertTrue(projects.iterator().hasNext());
        assertEquals("Test Project", projects.iterator().next().getName());
    }

    @Test
    void testUpdateProject()
    {
        when(projectRepository.existsByName("Test Project")).thenReturn(false);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(permissionRepository.findByName("project_Test Project")).thenReturn(Optional.of(testPermission));
        when(permissionRepository.findByName("see_users_project")).thenReturn(Optional.of(testSeeUserPermission));
        when(groupRepository.findByName("project_Test Project")).thenReturn(Optional.of(testGroup));

        Project updatedProject = new Project();
        updatedProject.setId(1L);
        updatedProject.setName("Updated Project");
        updatedProject.setContributors(new HashSet<>(){{add(testUser);}});
        projectService.updateProject(1L, updatedProject);

        verify(permissionRepository, times(1)).save(any());
        verify(groupRepository, times(1)).save(any());
        verify(projectRepository, times(1)).save(argThat(project ->
                project.getName().equals("Updated Project")
                ));
    }

    @Test
    void testDeleteProject()
    {
        when(projectRepository.existsById(1L)).thenReturn(true);
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(permissionRepository.findByName("project_Test Project")).thenReturn(Optional.of(testPermission));
        when(groupRepository.findByName("project_Test Project")).thenReturn(Optional.of(testGroup));
        when(userRepository.findByEmail("testuser@example.com")).thenReturn(Optional.of(testUser));

        projectService.deleteProject(1L);

        verify(groupRepository, times(1)).delete(any());
        verify(permissionRepository, times(1)).delete(any());
        verify(projectRepository, times(1)).delete(any());
    }
}
