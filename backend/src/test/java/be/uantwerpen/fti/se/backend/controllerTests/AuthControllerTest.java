package be.uantwerpen.fti.se.backend.controllerTests;

import be.uantwerpen.fti.se.backend.controller.AuthController;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserIdDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserLoginDTO;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.security.JWTUtil;
import be.uantwerpen.fti.se.backend.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "be\\.uantwerpen\\.fti\\.se\\.backend\\.security\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockBean
    private AuthService authService;
    @MockBean
    private UserRepository userRepository;

    @MockBean
    private JWTUtil jwtUtil;
    @MockBean
    private AuthenticationManager authManager;

    private User user;


    @BeforeEach
    void setup() throws ServletException, IOException {
        // Create test user
        user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setFirstName("Test");
        user.setLastName("User");

        clearInvocations(authService);
        clearInvocations(userRepository);
    }

    @Test
    public void testLogin() throws Exception {
        user.setPassword("password");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(user)).thenReturn("token");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO(user.getEmail(), user.getPassword()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jwt-token").value("token"));

        verify(authManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
        verify(jwtUtil, times(1)).generateToken(user);
    }

    @Test
    public void testLoginError() throws Exception {
        user.setPassword("password");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO(user.getEmail(), user.getPassword()))))
                .andExpect(status().isBadRequest());

        verify(authManager, times(1)).authenticate(any());
        verify(userRepository, times(1)).findByEmail(user.getEmail());
        verify(jwtUtil, times(0)).generateToken(user);
    }

    @Test
    public void testOTP() throws Exception {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        mockMvc.perform(post("/auth/OTP")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO(user.getEmail(), "generateOTP"))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/auth/OTP")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO(user.getEmail(), "somethingElse"))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/auth/OTP")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO("notExists", "generateOTP"))))
                .andExpect(status().isOk());

        verify(authService, times(1)).forgotPassword(user);
    }

    @Test
    public void testResetPassword() throws Exception {
        when(authService.resetUserPassword(any())).thenReturn(user);

        mockMvc.perform(post("/auth/resetPassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserChangePasswordDTO())))
                .andExpect(status().isOk());

        verify(userRepository, times(1)).save(user);
        verify(authService, times(1)).resetUserPassword(any());
    }

    @Test
    public void testResetPasswordError() throws Exception {
        when(authService.resetUserPassword(any())).thenReturn(null);

        mockMvc.perform(post("/auth/resetPassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserChangePasswordDTO())))
                .andExpect(status().isOk());

        verify(userRepository, times(0)).save(user);
        verify(authService, times(1)).resetUserPassword(any());
    }

    @Test
    public void testRegister() throws Exception {
        when(authService.register(any())).thenReturn(user);

        mockMvc.perform(put("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserEditDto())))
                .andExpect(status().isOk());

        verify(userRepository, times(1)).save(user);
        verify(authService, times(1)).register(any());
    }

    @Test
    public void testNewVerificationEmail() throws Exception {
        user.setVerified(false);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        mockMvc.perform(post("/auth/newVerificationEmail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserIdDTO(user.getId()))))
                .andExpect(status().isOk());

        when(userRepository.findById(2L)).thenReturn(Optional.empty());
        mockMvc.perform(post("/auth/newVerificationEmail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserIdDTO(2L))))
                .andExpect(status().isOk());

        user.setVerified(true);
        mockMvc.perform(post("/auth/newVerificationEmail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserIdDTO(user.getId()))))
                .andExpect(status().isOk());

        verify(userRepository, times(1)).save(user);
        verify(authService, times(1)).newValidationEmail(user);
    }

    @Test
    public void testValidateEmailToken() throws Exception {
        mockMvc.perform(post("/auth/validateEmail/something"))
                .andExpect(status().isOk());
        verify(authService, times(1)).verifyEmail("something");
    }

    @Test
    public void testValidationEmail() throws Exception {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));

        mockMvc.perform(get("/auth/validateEmail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO(user.getEmail(), "generateValidationEmail"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/auth/validateEmail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO(user.getEmail(), "somethingElse"))))
                .andExpect(status().isOk());

        when(userRepository.findByEmail("notExists")).thenReturn(Optional.empty());
        mockMvc.perform(get("/auth/validateEmail")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UserLoginDTO("notExists", "generateValidationEmail"))))
                .andExpect(status().isOk());

        verify(userRepository, times(2)).findByEmail(any());
        verify(authService, times(1)).newValidationEmail(user);
    }
}
