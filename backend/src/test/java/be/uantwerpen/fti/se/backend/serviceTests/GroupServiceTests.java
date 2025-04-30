package be.uantwerpen.fti.se.backend.serviceTests;


import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.groups.dto.NewGroupDto;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.GroupService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GroupServiceTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private GroupService groupService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @BeforeAll
    public void setUpRepository() {
        //Initialize the data here
    }

    @Test
    @Transactional
    public void createGroup() {
        String groupName = "Test group";
        NewGroupDto newGroup = new NewGroupDto();
        newGroup.setName(groupName);
        Group actualGroup = groupService.createNewGroup(newGroup);

        // Create the expected group
        Group expectedGroup = new Group();
        expectedGroup.setName(groupName);

        // Check
        assertEquals(expectedGroup.getName(), actualGroup.getName());
        assertEquals(expectedGroup.getId(), actualGroup.getId());
        assertEquals(expectedGroup.getPermissions(), actualGroup.getPermissions());
        assertEquals(expectedGroup.getUsers(), actualGroup.getUsers());
    }

    @Test
    @Transactional
    public void addAndRemovePermissionsById() {
        // Create new permission
        Permission testPermission = new Permission();
        testPermission.setName("Test permission");
        testPermission.setDescription("Test description");

        // Save the permission and get the ID
        testPermission = permissionRepository.save(testPermission);
        Long permissionId = testPermission.getId();

        // Create a new group
        Group testGroup = new Group();
        testGroup.setName("Test group");

        // Save the group and get the ID
        testGroup = groupRepository.save(testGroup);
        Long groupId = testGroup.getId();

        // Test add permission group service
        groupService.addPermissionById(groupId, permissionId);
        Optional<Group> testGroupOptional1 = groupRepository.findById(groupId);
        assertTrue(testGroupOptional1.isPresent());
        assertTrue(testGroupOptional1.get().getPermissions().contains(testPermission));

        // Test remove permission group service
        groupService.removePermissionById(groupId, permissionId);
        Optional<Group> testGroupOptional2 = groupRepository.findById(groupId);
        assertTrue(testGroupOptional2.isPresent());
        assertFalse(testGroupOptional2.get().getPermissions().contains(testPermission));
    }

    @Test
    @Transactional
    public void addAndRemoveUsersById() {
        // Create new user
        User testUser = new User("test1@test1.be", passwordEncoder.encode("test1"), "test1", "test1");

        // Save the user and get the ID
        testUser = userRepository.save(testUser);
        Long userId = testUser.getId();

        // Create a new group
        Group testGroup = new Group();
        testGroup.setName("Test group");

        // Save the group and get the ID
        testGroup = groupRepository.save(testGroup);
        Long groupId = testGroup.getId();

        // Test add user group service
        groupService.addUserById(groupId, userId);
        Optional<Group> testGroupOptional1 = groupRepository.findById(groupId);
        assertTrue(testGroupOptional1.isPresent());
        assertTrue(testGroupOptional1.get().getUsers().contains(testUser));

        // Test remove user group service
        groupService.removeUserById(groupId, userId);
        Optional<Group> testGroupOptional2 = groupRepository.findById(groupId);
        assertTrue(testGroupOptional2.isPresent());
        assertFalse(testGroupOptional2.get().getUsers().contains(testUser));
    }

    @Test
    public void deleteGroupById()
    {
        assertThrows(ResponseStatusException.class, () -> groupService.deleteGroupById(999L));
        assertThrows(ResponseStatusException.class, () -> groupService
                .deleteGroupById(groupRepository.findByName("Admins").get().getId()));
        assertThrows(ResponseStatusException.class, () -> groupService
                .deleteGroupById(groupRepository.findByName("Users").get().getId()));

        Group testGroup = new Group("Test Group");
        User u = userRepository.findById(1L).get();
        testGroup.setUsers(List.of(u));
        u.addGroup(testGroup);
        testGroup = groupRepository.save(testGroup);
        userRepository.save(u);
        int partIn = u.getGroups().size();

        groupService.deleteGroupById(testGroup.getId());
        assertEquals(partIn, userRepository.findById(1L).get().getGroups().size() + 1);
    }
}
