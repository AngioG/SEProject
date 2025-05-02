package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private GroupRepository groupRepository;

    @Autowired private AuthenticationManager authManager;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
    private Group userGroup;
    @Mock
    private Group pendingGroup;

    private User user;

    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setFirstName("Test");
        user.setLastName("User");

        when(userGroup.getUsers()).thenReturn(List.of(user));
        when(pendingGroup.getUsers()).thenReturn(List.of());
    }

    @Test
    public void testGetAll() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/users")).andExpect(status().isOk());
        mockMvc.perform(get("/users/1")).andExpect(status().isOk());
        mockMvc.perform(get("/users/3")).andExpect(status().isNotFound());

    }

    @Test
    public void testGetAllProjectPermission() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("see_users_project"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(get("/users")).andExpect(status().isOk());
        mockMvc.perform(get("/users/1")).andExpect(status().isOk());
        mockMvc.perform(get("/users/3")).andExpect(status().isNotFound());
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

        when(userService.updateUserInformation(any(), any())).thenReturn(userRepository.findById(1L).get());
        mockMvc.perform(post("/users/edit_with_password/"+1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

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

        when(userService.updateUserInformationNoPw(any(), any())).thenReturn(userRepository.findById(1L).get());
        mockMvc.perform(post("/users/edit_without_password/"+1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        verify(userService, times(1)).updateUserInformationNoPw(any(), any());
    }

    @Test
    public void testNewUser() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        when(userService.createUser(any())).thenReturn(userRepository.findById(1L).get());
        mockMvc.perform(put("/users/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        verify(userService, times(1)).createUser(any());
    }

    @Test
    public void testDelete() throws Exception {
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("manage_users"));
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        mockMvc.perform(delete("/users/" + userRepository.findByEmail("admin").get().getId()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/users/" + 10))
                .andExpect(status().isNotFound());

        User newUser = new User();
        userRepository.save(newUser);
        mockMvc.perform(delete("/users/" + newUser.getId()))
                .andExpect(status().isOk());

        verify(userService, times(1)).removeUserById(newUser.getId());
    }

//    @Test
//    public void testGetCurrent() throws Exception {
//        UsernamePasswordAuthenticationToken authInputToken =
//                new UsernamePasswordAuthenticationToken("admin", "admin");
//
//        authManager.authenticate(authInputToken);
//
//        MvcResult result = mockMvc.perform(get("/users/current"))
//                .andExpect(status().isOk()).andReturn();
//
//        String json = result.getResponse().getContentAsString();
//        CollectionType collectionType = objectMapper.getTypeFactory().constructCollectionType(List.class, UserGetDto.class);
//        UserGetDto user = objectMapper.readValue(json, collectionType);
//
//        assertNotNull(user);
//        assertEquals("admin", user.getEmail());
//    }
}
