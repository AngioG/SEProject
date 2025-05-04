package be.uantwerpen.fti.se.backend.controllerTests;


import be.uantwerpen.fti.se.backend.controller.PermissionController;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.service.DatabaseLoaderDev;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = PermissionController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "be\\.uantwerpen\\.fti\\.se\\.backend\\.security\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false)
public class PermissionControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private WebApplicationContext webApplicationContext;

    private ObjectMapper objectMapper = new ObjectMapper();

    @MockBean
    private GroupRepository groupRepository;
    @MockBean
    private PermissionService permissionService;
    @MockBean
    private PermissionRepository permissionRepository;

    @MockBean
    private DatabaseLoaderDev dbLoader;

    private User user;
    private Permission permission;
    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        permission = new Permission();
        permission.setName("Test");

        clearInvocations(groupRepository);
    }

    @Test
    void testNewPermission() throws Exception {
        Group group = new Group("Admins");
        when(groupRepository.findByName("Admins")).thenReturn(Optional.of(group));
        assertEquals(0, group.getPermissions().size());

        mockMvc.perform(put("/permissions/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PermissionEditDTO())))
                .andExpect(status().isOk());

        assertEquals(1, group.getPermissions().size());
        verify(permissionService, times(1)).NewPermission(any());
        verify(groupRepository, times(1)).findByName("Admins");
        verify(permissionRepository, times(1)).save(any());
        verify(groupRepository, times(1)).save(group);
    }

    @Test
    void testGetAllPermissions() throws Exception {
        when(permissionRepository.findAll()).thenReturn(List.of(new Permission("stub", "permission")));

        MvcResult result = mockMvc.perform(get("/permissions"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, Permission.class);
        List<Permission> permissions = objectMapper.readValue(json, collectionType);

        assertNotNull(permissions);
        assertEquals(1, permissions.size());
        assertEquals("stub", permissions.get(0).getName());
    }

    @Test
    void testSeePermissions() throws Exception {
        long id = 1;
        when(permissionRepository.findById(id)).thenReturn(Optional.of(new Permission("stub", "permission")));

        MvcResult result = mockMvc.perform(get("/permissions/get/1"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        Permission permissions = objectMapper.readValue(json, Permission.class);

        assertNotNull(permissions);
        assertEquals("stub", permissions.getName());
    }

    @Test
    void testDelete() throws Exception {
        long id = 1;
        when(permissionRepository.findById(id)).thenReturn(Optional.of(new Permission("stub", "permission")));
        when(groupRepository.findAll()).thenReturn(new java.util.ArrayList<>());

        mockMvc.perform(delete("/permissions/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteUnexisting() throws Exception {
        long id = 1;
        when(permissionRepository.findById(id)).thenReturn(Optional.empty());
        when(groupRepository.findAll()).thenReturn(new java.util.ArrayList<Group>());

        mockMvc.perform(delete("/permissions/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdatePermission() throws Exception {
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));
        when(permissionRepository.findById(2L)).thenReturn(Optional.empty());
        Permission updatedPermission = new Permission();
        when(permissionService.EditPermission(any(PermissionEditDTO.class), eq(permission))).thenReturn(updatedPermission);

        mockMvc.perform(post("/permissions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PermissionEditDTO())))
                .andExpect(status().isOk());
        mockMvc.perform(post("/permissions/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PermissionEditDTO())))
                .andExpect(status().isNotFound());

        verify(permissionService, times(1)).EditPermission(any(PermissionEditDTO.class), eq(permission));
        verify(permissionRepository, times(1)).save(updatedPermission);
    }
}
