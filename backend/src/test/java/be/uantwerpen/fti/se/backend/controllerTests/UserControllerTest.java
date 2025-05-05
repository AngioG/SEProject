package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.exceptions.InsufficientCoinsException;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.AuthService;
import be.uantwerpen.fti.se.backend.service.DatabaseLoaderDev;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import be.uantwerpen.fti.se.backend.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    DatabaseLoaderDev db;

    @Mock
    private Authentication mockAuth;

    @MockBean
    private GroupRepository groupRepository;

    @Autowired
    private AuthenticationManager authManager;

    @MockBean
    private UserService userService;

    @MockBean
    private AuthService authService;

    @MockBean
    private PermissionService permissionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
    private Group userGroup;
    @Mock
    private Group pendingGroup;

    private User user;
    private User admin;
    private User pending;
    private User noVerified;

    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setEmail("email@email.com");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setVerified(true);
        user.setGroups(Set.of(userGroup));

        admin = new User();
        user.setEmail("admin");
        admin.setId(2L);
        admin.setFirstName("Admin");
        admin.setLastName("Admin");
        admin.setVerified(true);

        pending = new User();
        pending.setEmail("pending");
        pending.setId(3L);
        pending.setFirstName("Pending");
        pending.setLastName("Pending");
        pending.setVerified(true);

        noVerified = new User();
        noVerified.setId(4L);
        noVerified.setEmail("noverified");
        noVerified.setFirstName("NoVerified");
        noVerified.setLastName("Email");
        noVerified.setPreviousGroups(Set.of(userGroup.getId()));
        noVerified.setVerified(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userRepository.findByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
        when(userRepository.findByEmail(pending.getEmail())).thenReturn(Optional.of(pending));
        when(userRepository.findByEmail(noVerified.getEmail())).thenReturn(Optional.of(noVerified));

        when(groupRepository.findByName("Users")).thenReturn(Optional.of(userGroup));
        when(groupRepository.findByName("Pending")).thenReturn(Optional.of(pendingGroup));

        when(userGroup.getId()).thenReturn(1L);
        when(userGroup.getUsers()).thenReturn(List.of(user, admin));
        when(pendingGroup.getUsers()).thenReturn(List.of(pending));
    }

    @Test
    public void testGetAll() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/users")).andExpect(status().isOk());
        mockMvc.perform(get("/users/1")).andExpect(status().isOk());
        mockMvc.perform(get("/users/13")).andExpect(status().isNotFound());

    }

    @Test
    public void testGetAllProjectPermission() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_users_project"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/users")).andExpect(status().isOk());
        mockMvc.perform(get("/users/1")).andExpect(status().isOk());
        mockMvc.perform(get("/users/"+pending.getId())).andExpect(status().isNotFound());
        mockMvc.perform(get("/users/13")).andExpect(status().isNotFound());
    }

    @Test
    public void testGetPending() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/users/pending")).andExpect(status().isOk());
    }

    @Test
    public void testAccept() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        Long id = 1L;

        mockMvc.perform(post("/users/" + id + "/accept")).andExpect(status().isOk());
        verify(userService, times(1)).acceptUser(id);
    }

    @Test
    public void testEditUser() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/users/edit_with_password/" + 10)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isNotFound());

        when(userService.updateUserInformation(any(), any())).thenReturn(user);
        mockMvc.perform(post("/users/edit_with_password/"+1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        verify(userRepository, times(1)).save(user);
        verify(userService, times(1)).updateUserInformation(any(), any());
    }

    @Test
    public void testEditUserNoPw() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/users/edit_without_password/" + 10)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isNotFound());

        when(userService.updateUserInformationNoPw(any(), any())).thenReturn(user);
        mockMvc.perform(post("/users/edit_without_password/"+1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        verify(userRepository, times(1)).save(user);
        verify(userService, times(1)).updateUserInformationNoPw(any(), any());
    }

    @Test
    public void testNewUser() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(userService.createUser(any())).thenReturn(user);
        mockMvc.perform(put("/users/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        verify(userService, times(1)).createUser(any());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void testDelete() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/users/" + admin.getId()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/users/" + 10))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/users/" + user.getId()))
                .andExpect(status().isOk());

        verify(userService, times(1)).removeUserById(user.getId());
    }

    @Test
    public void testGetCurrent() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn(admin.getEmail());

         mockMvc.perform(get("/users/current"))
                .andExpect(status().isOk())
                 .andExpect(jsonPath("$.firstName").value("Admin"));
    }

    @Test
    void testNonExistingCurrentUser() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn("notExistingEmail");
        when(userRepository.findByEmail("notExistingEmail")).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/current"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/users/current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isBadRequest());
        when(userService.updateUserInformation(any(), any())).thenReturn(user);
        mockMvc.perform(post("/users/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserChangePasswordDTO())))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/users/permissions"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void updateCurrent() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn(user.getEmail());

        UserEditDto body = new UserEditDto("New", "Name", user.getEmail(), "", "", 0);

        when(userService.updateUserInformation(any(), any())).thenReturn(user);
        mockMvc.perform(post("/users/current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());

        assertTrue(user.isVerified());
        assertEquals(0, user.getPreviousGroups().size());
        assertEquals(1, user.getGroups().size());
        verify(authService, times(0)).newValidationEmail(user);
        verify(userService, times(1)).updateUserInformation(eq(user), any());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void changeCurrentEmail() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn(user.getEmail());

        UserEditDto body = new UserEditDto("New", "Name", "another@email.com", "", "", 0);

        when(userService.updateUserInformation(any(), any())).thenReturn(user);
        mockMvc.perform(post("/users/current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());

        assertFalse(user.isVerified());
        assertEquals(1, user.getPreviousGroups().size());
        assertEquals(0, user.getGroups().size());
        verify(authService, times(1)).newValidationEmail(user);
        verify(userService, times(1)).updateUserInformation(eq(user), any());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void changeCurrentNotVerified() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn(noVerified.getEmail());

        when(userService.updateUserInformation(any(), any())).thenReturn(noVerified);
        mockMvc.perform(post("/users/current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        assertFalse(noVerified.isVerified());
        assertEquals(1, noVerified.getPreviousGroups().size());
        assertEquals(0, noVerified.getGroups().size());
        verify(authService, times(1)).newValidationEmail(noVerified);
        verify(userService, times(1)).updateUserInformation(eq(noVerified), any());
        verify(userRepository, times(1)).save(noVerified);
    }

    @Test
    public void updateCurrentPasswords() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn(user.getEmail());

        when(userService.updateUserPassword(any(), any())).thenReturn(user);
        mockMvc.perform(post("/users/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserChangePasswordDTO())))
                .andExpect(status().isOk());

        verify(userService, times(1)).updateUserPassword(eq(user), any());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    public void testGetCurrentPermissions() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(mockAuth);
        when(mockAuth.getName()).thenReturn(admin.getEmail());

        when(permissionService.GetUserPermissions(admin)).thenReturn(Set.of(new Permission("permission", "")));

        mockMvc.perform(get("/users/permissions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("permission"));
    }

    @Test
    public void removeCoins() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/users/removeCoins/1"))
                .andExpect(status().isOk());
        verify(userService, times(1)).removeCoinsById(user.getId(), 1);
    }

    @Test
    public void removeNegativeCoins() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(post("/users/removeCoins/-1"))
                .andExpect(status().isBadRequest());
        verify(userService, times(0)).removeCoinsById(user.getId(), -1);
    }

    @Test
    public void removeTooManyCoins() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("buy_products"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        doThrow(new InsufficientCoinsException()).when(userService).removeCoinsById(user.getId(), 1000);

        mockMvc.perform(post("/users/removeCoins/1000"))
                .andExpect(status().isBadRequest());
        verify(userService, times(1)).removeCoinsById(user.getId(), 1000);
    }
}
