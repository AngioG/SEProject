package be.uantwerpen.fti.se.backend.RepositoryTests;

import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PermissionRepositoryTest {
    @Autowired
    private PermissionRepository permissionRepository;

    @Test
    @Transactional
    public void addRemovePermission() {
        Permission newPermission = new Permission("test", "permission used for test purposes, should not be present in production");
        Permission check = permissionRepository.save(newPermission);
        assertTrue(permissionRepository.existsById(check.getId()));
        permissionRepository.deleteById(check.getId());
        assertFalse(permissionRepository.existsById(check.getId()));
    }
}
