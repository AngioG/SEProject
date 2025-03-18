package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.security.SecurityConfig;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PermissionServiceTests {
    @Autowired
    private PermissionService permissionService;
    private ModelMapper modelMapper = new ModelMapper();

    @Mock
    private Permission permission;
    @Mock
    private static PermissionRepository permissionRepository;

    @BeforeAll
    public void setMockBehaviors() {
        long id = 1;
        when(permissionRepository.findById(id)).thenReturn(Optional.ofNullable(permission));
    }

    @Test
    public void testEmptyName() {
        when(permission.getName()).thenReturn("");
        assertThrows(ResponseStatusException.class, () -> {
            long id = 1;
            permissionService.NewPermission(modelMapper.map(permissionRepository.findById(id), PermissionEditDTO.class));
        });
    }
}
