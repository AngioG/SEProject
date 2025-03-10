package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectService
{
    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private GroupRepository groupRepository;

    private final String PREFIX_PERMISSION = "project_";

    @Autowired
    private UserRepository userRepository;


    public boolean hasAccessToProject(Long projectId) {
        // Get the currently authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Fetch the project from the database
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));

        // Build the required permission string
        String requiredPermission = "project_" + project.getName();

        // Get user authorities (permissions)
        var userPermissions = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        // Check if user has the required permission
        return userPermissions.contains(requiredPermission);
    }

    public void createProject(Project project)
    {
        if (projectRepository.existsByName(project.getName())) // Prevents projects with the same name, so permissions are unique
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project name already exists");

        // Create a new group
        Group group = new Group(PREFIX_PERMISSION + project.getName());
        groupRepository.save(group);

        // Add 2 permissions to group: access to project (new) + access to view all users (already exists)
        Permission groupPermission = new Permission(PREFIX_PERMISSION + project.getName(), "Group permission");
        Permission seeUserPermission = permissionRepository.findByName("see_users")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission not found"));

        List<Permission> permissions = new ArrayList<>()
        {{
            add(groupPermission);
            add(seeUserPermission);
        }};

        group.setPermissions(permissions);

        // Add All contributors to group and the other way
        List<User> users = getContributors(project);
        for (User u : users)
        {
            Set<Group> currentUserGroups = u.getGroups();
            currentUserGroups.add(group);
            u.setGroups(currentUserGroups);
        }
        group.setUsers(users);

        // Save all in repositories
        permissionRepository.saveAll(permissions);
        groupRepository.save(group);
        userRepository.saveAll(users);
        projectRepository.save(project);
    }

    public Iterable<Project> getMyProjects()
    {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = principal.toString();

        // Find the user by email
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        return projectRepository.findByContributorId(user.get().getId());
    }

    public void updateProject(long id, Project project)
    {
        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));

        Permission existingPermission = permissionRepository.findByName(PREFIX_PERMISSION + existingProject.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission not found"));

        Group existingGroup = groupRepository.findByName(PREFIX_PERMISSION + existingProject.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        // Change permission name
        existingPermission.setName(PREFIX_PERMISSION + project.getName());
        permissionRepository.save(existingPermission);

        // Change group name
        existingGroup.setName(PREFIX_PERMISSION + project.getName());
        groupRepository.save(existingGroup);

        // Change project
        existingProject.setName(project.getName());
        existingProject.setDescription(project.getDescription());
        existingProject.setStatus(project.getStatus());
        existingProject.setContributors(project.getContributors());
        projectRepository.save(existingProject);
    }

    public void deleteProject(long id)
    {
        if(!projectRepository.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project does not exist");


        Project existingProject = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        Permission existingPermission = permissionRepository.findByName(PREFIX_PERMISSION + existingProject.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Permission not found"));
        Group existingGroup = groupRepository.findByName(PREFIX_PERMISSION + existingProject.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        List<User> users = getContributors(existingProject);
        for (User u : users)
        {
            u.getGroups().remove(existingGroup);
        }

        groupRepository.delete(existingGroup);
        permissionRepository.delete(existingPermission);
        projectRepository.delete(existingProject);
    }



    /**
     * Retrieves all the contributors from a project by their names
     * @param project the project
     * @return all contributors
     */
    public List<User> getContributors(Project project)
    {
        Set<User> contributorNames = project.getContributors();
        List<User> contributors = new ArrayList<>();

        for (User contributor : contributorNames)
        {
            User fullUser = userRepository.findByEmail(contributor.getEmail()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            contributors.add(fullUser);
        }

        return contributors;
    }
}
