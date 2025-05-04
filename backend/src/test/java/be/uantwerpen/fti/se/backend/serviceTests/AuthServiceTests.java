package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.users.SecureToken;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.AuthService;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AuthServiceTests {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AuthService authService;
    @Autowired private AuthenticationManager authManager;


    private User user;
    private String pw = "Password1";
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private GroupRepository groupRepository;

    @BeforeEach
    public void setUp() {
        user = new User("email@gmail.com", passwordEncoder.encode(pw), "name", "lastName");
        userRepository.save(user);
    }

    @AfterEach
    public void cleanRepository() {
        userRepository.delete(user);
    }

    @Test
    public void testOldUserDeleted() throws MessagingException {
        user.setRegisteredOn(LocalDateTime.now().minusHours(37));
        user.setVerified(false);
        userRepository.save(user);
        assertThrows(ResponseStatusException.class, () -> {
            authService.resetUserPassword(new UserChangePasswordDTO("Anything", pw, pw));
        });

        assertEquals(Optional.empty(), userRepository.findByEmail(user.getEmail()));
    }

    @Test
    public void testForgotPassword() throws MessagingException {
        assertThrows(ResponseStatusException.class, () -> {authService.forgotPassword(null);});

        assertNull(user.getToken());
        authService.forgotPassword(user);
        assertNotNull(user.getToken());
    }

    @Test
    @Transactional
    public void testResetPassword() throws MessagingException {
        user.setToken(new SecureToken(user));
        assertNotNull(user.getToken());
        userRepository.save(user);

        assertThrows(ResponseStatusException.class, () -> {authService.resetUserPassword(
                null
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.resetUserPassword(
                new UserChangePasswordDTO("Anything", pw, "Different1")
        );});

        assertThrows(ResponseStatusException.class, () -> {authService.resetUserPassword(
                new UserChangePasswordDTO("NotAToken", pw, pw)
        );});

        assertThrows(ResponseStatusException.class, () -> {authService.resetUserPassword(
                new UserChangePasswordDTO(user.getToken().getToken(), "NotValidPw", "NotValidPw")
        );});

        String newPw = "Password2";
        user = authService.resetUserPassword(new UserChangePasswordDTO(user.getToken().getToken(), newPw, newPw));
        assertNull(user.getToken());
        userRepository.save(user);

        UsernamePasswordAuthenticationToken authInputToken =
                new UsernamePasswordAuthenticationToken(user.getEmail(), newPw);

        authManager.authenticate(authInputToken);
    }

    @Test
    public void testOldToken() throws MessagingException {
        SecureToken secureToken = new SecureToken(user);
        secureToken.setExpiresAt(LocalDateTime.now().minusHours(25));
        user.setToken(secureToken);
        assertNotNull(user.getToken());
        userRepository.save(user);

        assertThrows(ResponseStatusException.class, () -> {authService.resetUserPassword(
                new UserChangePasswordDTO(user.getToken().getToken(), pw, pw)
        );});
        assertNull(userRepository.findByEmail(user.getEmail()).get().getToken());
    }

    @Test
    public void testExpiredToken() {
        SecureToken secureToken = new SecureToken(user);
        secureToken.setExpiresAt(LocalDateTime.now().minusHours(2));
        user.setToken(secureToken);
        assertNotNull(user.getToken());
        userRepository.save(user);

        assertThrows(ResponseStatusException.class, () -> {authService.resetUserPassword(
                new UserChangePasswordDTO(user.getToken().getToken(), pw, pw)
        );});
        assertNotNull(userRepository.findByEmail(user.getEmail()).get().getToken());
    }

    @Test
    public void testRegisterUser() {
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                null
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("", "b", "valid.email@gmail.com", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("Admin", "b", "valid.email@gmail.com", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "", "valid.email@gmail.com", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "b", "", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "b", "valid.email@gmail.com", null, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "b", "notAnEmail", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "b", "notAn@email", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "b", "valid.email@gmail.com", pw, "different", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {authService.register(
                new UserEditDto("a", "b", "valid.email@gmail.com", "NotValid", "NotValid", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {
            User register = authService.register(
                    new UserEditDto("a", "b", "valid.email@gmail.com", pw, "AnotherPw2", 0)
            );
        });

       User registered = authService.register(new UserEditDto("a", "b", "valid.email@gmail.com", pw, pw, 125));
       assertNotNull(registered);
       assertNotNull(registered.getToken());
       assertFalse(registered.isVerified());
       assertEquals("valid.email@gmail.com", registered.getEmail());
       assertEquals(0, registered.getImagineCoinBalance());
       if(LocalDateTime.now().isAfter(registered.getRegisteredOn().plusMinutes(2)) ||
                LocalDateTime.now().isBefore(registered.getRegisteredOn().minusMinutes(2))) {
            fail();
        }
       if(LocalDateTime.now().plusHours(1).isAfter(registered.getToken().getExpiresAt().plusMinutes(2)) ||
                LocalDateTime.now().plusHours(1).isBefore(registered.getToken().getExpiresAt().minusMinutes(2))) {
            fail();
        }


       userRepository.save(registered);
        UsernamePasswordAuthenticationToken authInputToken =
                new UsernamePasswordAuthenticationToken(registered.getEmail(), pw);

        authManager.authenticate(authInputToken);
    }

    @Test
    public void testVerifyEmail() throws MessagingException {
        assertThrows(ResponseStatusException.class, () -> {
            authService.verifyEmail("Not a token");
        });

        assertThrows(ResponseStatusException.class, () -> {
            authService.verifyEmail(null);
        });

        user.setVerified(false);
        user.setToken(new SecureToken(user));
        userRepository.save(user);

        authService.verifyEmail(user.getToken().getToken());
        user = userRepository.findByEmail(user.getEmail()).get();
        assertNull(user.getToken());
        assertTrue(user.isVerified());
        assertEquals(1, user.getGroups().size());
        assertEquals("Pending", user.getGroups().stream().findFirst().get().getName());
    }

    @Test
    public void testChangeEmail() throws MessagingException {
        user.setVerified(false);
        user.setToken(new SecureToken(user));
        user.setPreviousGroups(Set.of(
                groupRepository.findByName("Users").get().getId()
        ));
        userRepository.save(user);

        authService.verifyEmail(user.getToken().getToken());
        user = userRepository.findByEmail(user.getEmail()).get();
        assertNull(user.getToken());
        assertTrue(user.isVerified());
        assertEquals(1, user.getGroups().size());
        assertEquals("Users", user.getGroups().stream().findFirst().get().getName());
    }


}
