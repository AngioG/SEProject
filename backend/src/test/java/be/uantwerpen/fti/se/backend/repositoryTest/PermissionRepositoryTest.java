package be.uantwerpen.fti.se.backend.repositoryTest;

import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PermissionRepositoryTest {
    @InjectMocks
    PermissionRepository permissionRepository;
}
