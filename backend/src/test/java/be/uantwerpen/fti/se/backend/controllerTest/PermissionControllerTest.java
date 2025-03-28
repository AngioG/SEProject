package be.uantwerpen.fti.se.backend.controllerTest;



import be.uantwerpen.fti.se.backend.controller.PermissionController;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.permissions.dto.PermissionEditDTO;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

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

    @Test
    void testGetAllPermissions() throws Exception {
        when(permissionRepository.findAll()).thenReturn(List.of(new Permission("stub", "permission")));

        MvcResult result = mockMvc.perform(get("/permissions/all"))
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
        when(groupRepository.findAll()).thenReturn(new java.util.ArrayList<Group>());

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
}
