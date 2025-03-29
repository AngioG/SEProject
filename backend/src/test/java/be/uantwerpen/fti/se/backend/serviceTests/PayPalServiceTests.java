package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.PayPalService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PayPalServiceTests {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PayPalService payPalService;


    @BeforeAll
    public void setUpRepository() {
        //Initialize the data here
    }

    @Test
    @Transactional
    public void addCoinsById() {
        User user = new User("test1@test1.be", passwordEncoder.encode("test1"), "test1", "test1");
        user = userRepository.save(user);
        Long userId = user.getId();
        payPalService.addCoinsById(userId, 20);
        Optional<User> userOptional = userRepository.findById(userId);
        assertTrue(userOptional.isPresent());
        user = userOptional.get();
        assertEquals(20, user.getImagineCoinBalance());
        userRepository.save(user);
    }
}
