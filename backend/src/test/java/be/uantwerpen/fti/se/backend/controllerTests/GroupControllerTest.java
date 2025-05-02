package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.groups.dto.NewGroupDto;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.service.DatabaseLoaderDev;
import be.uantwerpen.fti.se.backend.service.GroupService;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class GroupControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private GroupService groupService;
    @MockBean
    private GroupRepository groupRepository;
    @MockBean
    private DatabaseLoaderDev db;


    private User user;
    private Group group;

    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        group = new Group();
        group.setId(1L);
        group.setName("TestGroup");

        clearInvocations(groupRepository);
    }

    @Test
    public void testCreateGroup() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(groupService.createNewGroup(any())).thenReturn(group);

        mockMvc.perform(put("/groups/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new NewGroupDto())))
                .andExpect(status().isOk());

        verify(groupService, times(1)).createNewGroup(any());
        verify(groupRepository, times(1)).save(group);
    }

    @Test
    public void testAddPermission() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"),
                new SimpleGrantedAuthority("manage_permissions"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/groups/permission/"+group.getId() + "/1"))
                .andExpect(status().isOk());

        verify(groupService, times(1)).addPermissionById(group.getId(), 1L);
    }

    @Test
    public void testRemovePermission() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"),
                new SimpleGrantedAuthority("manage_permissions"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(groupRepository.findById(group.getId())).thenReturn(Optional.of(group));

        mockMvc.perform(delete("/groups/permission/"+group.getId() + "/1"))
                .andExpect(status().isOk());

        verify(groupService, times(1)).removePermissionById(group.getId(), 1L);
    }

    @Test
    public void testRemovePermissionError() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"),
                new SimpleGrantedAuthority("manage_permissions"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(groupRepository.findById(2L)).thenReturn(Optional.of(new Group("Users")));
        when(groupRepository.findById(3L)).thenReturn(Optional.of(new Group("Admins")));
        when(groupRepository.findById(4L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/groups/permission/2/2"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/groups/permission/3/1"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/groups/permission/4/3"))
                .andExpect(status().isNotFound());

        verify(groupService, times(0)).removePermissionById(any(), any());
    }

    @Test
    public void testAddUser() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"),
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/groups/user/1/1"))
                .andExpect(status().isOk());

        verify(groupService, times(1)).addUserById(1L, 1L);
    }

    @Test
    public void testRemoveUser() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"),
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/groups/user/1/1"))
                .andExpect(status().isOk());

        verify(groupService, times(1)).removeUserById(1L, 1L);
    }

    @Test
    public void testGetAll() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_groups"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(groupRepository.findAll()).thenReturn(List.of(group));

        mockMvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value(group.getName()));

        verify(groupRepository, times(1)).findAll();
    }

    @Test
    public void testGetById() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_groups"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(groupRepository.findById(group.getId())).thenReturn(Optional.of(group));
        when(groupRepository.findById(3L)).thenReturn(Optional.empty());


        mockMvc.perform(get("/groups/"+group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(group.getName()));
        mockMvc.perform(get("/groups/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testSeeUsers() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_groups"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        group.setUsers(List.of(user));
        when(groupRepository.findById(group.getId())).thenReturn(Optional.of(group));
        when(groupRepository.findById(3L)).thenReturn(Optional.empty());


        mockMvc.perform(get("/groups/users/"+group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value(user.getFirstName()));
        mockMvc.perform(get("/groups/users/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDelete() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_groups"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/groups/1"))
                .andExpect(status().isOk());

        verify(groupService, times(1)).deleteGroupById(1L);
    }

}
