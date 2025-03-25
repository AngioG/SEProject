package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserServiceTests {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;


    @BeforeAll
    public void setUpRepository() {
        userRepository.deleteAll();

    }


    @Test
    public void deleteUser() {
        User user = new User("test@test.be", passwordEncoder.encode("password"), "Jhon", "Doe");
        user = userRepository.save(user);
        Long userId = user.getId();
        userService.removeUserById(userId);
        assertFalse(userRepository.existsById(userId));
    }

    @Test
    public void addUser() {
        User user = new User("test@test.be", passwordEncoder.encode("password"), "Jhon", "Doe");
        user = userRepository.save(user);
        Long userId = user.getId();
        assertTrue(userRepository.existsById(userId));
    }
}
