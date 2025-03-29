package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@WebAppConfiguration
public class PermissionServiceTests {
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private PermissionRepository permissionRepository;
    private ModelMapper modelMapper = new ModelMapper();

    @Mock
    private Permission permission;

    @Test
    public void testEmptyName() {
        assertThrows(ResponseStatusException.class, () -> {
            permissionService.NewPermission(new PermissionEditDTO("", ""));
        });
    }

    @Test
    @Transactional
    public void addPermission() {
        var newPermission = new PermissionEditDTO("test", "permission used for test purposes, should not be present in production");
        Permission check = permissionService.NewPermission(newPermission);
        assertFalse(permissionRepository.existsById(check.getId()));
        assertEquals(check.getName(), newPermission.getName());
        assertEquals(check.getDescription(), newPermission.getDescription());
    }

    @Test
    @Transactional
    public void editPermission() {
        var oldPermission = new Permission("test", "permission used for test purposes");
        permissionRepository.save(oldPermission);
        assertTrue(permissionRepository.existsById(oldPermission.getId()));
        var newPermission = new PermissionEditDTO("test", "permission used for test purposes, should not be present in production");
        Permission check = permissionService.EditPermission(newPermission, oldPermission);
        assertEquals(oldPermission.getName(), check.getName());
        assertEquals(newPermission.getDescription(), check.getDescription());
        permissionRepository.deleteById(oldPermission.getId());
        assertFalse(permissionRepository.existsById(oldPermission.getId()));
    }

    @Test
    public void testDuplicateName() {
        var oldPermission = new Permission("test", "permission used for test purposes");
        permissionRepository.save(oldPermission);
        var newPermission = new PermissionEditDTO("test", "test");
        assertThrows(ResponseStatusException.class, () -> {
            permissionService.NewPermission(newPermission);
        });
        Permission check = permissionRepository.findById(oldPermission.getId()).get();
        assertEquals(oldPermission.getName(), check.getName());
        assertEquals(oldPermission.getDescription(), check.getDescription());
        permissionRepository.deleteById(oldPermission.getId());
        assertFalse(permissionRepository.existsById(oldPermission.getId()));
    }

    @Test
    public void testEditName() {
        var oldPermission = new Permission("test", "permission used for test purposes");
        permissionRepository.save(oldPermission);
        System.out.println(permissionRepository.findAll());
        var newPermission = new PermissionEditDTO("test2", "test");
        assertThrows(ResponseStatusException.class, () -> {
            permissionService.EditPermission(newPermission, oldPermission);
        });
        Permission check = permissionRepository.findById(oldPermission.getId()).get();
        assertEquals(oldPermission.getName(), check.getName());
        assertEquals(oldPermission.getDescription(), check.getDescription());
        permissionRepository.deleteById(oldPermission.getId());
        assertFalse(permissionRepository.existsById(oldPermission.getId()));
        permissionRepository.deleteById(oldPermission.getId());
        assertFalse(permissionRepository.existsById(oldPermission.getId()));
    }


    @Test
    public void testUserPermissions() {
        Group mockGroup = mock(Group.class);
        User mockUser = mock(User.class);
        when(mockUser.getGroups()).thenReturn(Set.of(mockGroup));
        when(mockGroup.getPermissions()).thenReturn(List.of(permission));

        Set<Permission> permissions = permissionService.GetUserPermissions(mockUser);
        assertEquals(1, permissions.size());
        assertEquals(permission, permissions.iterator().next());
    }

    @Test
    public void testEmptyUserPermissions() {
        User mockUser = mock(User.class);
        when(mockUser.getGroups()).thenReturn(Set.of());

        Set<Permission> permissions = permissionService.GetUserPermissions(mockUser);
        assertEquals(0, permissions.size());
    }

    @Test()
    public void testUserPermissionNull(){
        assertThrows(ResponseStatusException.class, () -> {
            permissionService.GetUserPermissions(null);
        });
    }
}
