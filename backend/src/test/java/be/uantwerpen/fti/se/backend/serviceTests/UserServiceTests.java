package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.exceptions.InsufficientCoinsException;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.UserService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserServiceTests {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;
    @Autowired
    private GroupRepository groupRepository;

    private static String pw = "Password1";

    @BeforeAll
    public void setUpRepository() {
    }

    @Test
    @Transactional
    public void createUser() {
        User newUser = userService.createUser(getUserDTO());

        assertEquals(Set.of(groupRepository.findByName("Users").get()), newUser.getGroups());
        assertEquals(passwordEncoder.encode(pw), newUser.getPassword());
    }


    @Test
    @Transactional
    public void deleteUser() {
        User user = new User("test1@test1.be", passwordEncoder.encode("test1"), "test1", "test1");
        user = userRepository.save(user);
        Long userId = user.getId();
        userService.removeUserById(userId);
        assertFalse(userRepository.existsById(userId));
    }



    @Test
    @Transactional
    public void removeCoinsAboveBalance() {
        User user = new User("test3@test3.be", passwordEncoder.encode("test3"), "test3", "test3");
        user.setImagineCoinBalance(20.00);
        user = userRepository.save(user);
        Long userId = user.getId();
        try {
            userService.removeCoinsById(userId, 30.00);
            Assertions.fail();
        } catch (InsufficientCoinsException e) {
            assertTrue(true);
        }
    }

    private UserEditDto getUserDTO() {
        return new UserEditDto("John", "Doe", "j.d@gmail.com", pw, pw,0 );
    }
}
