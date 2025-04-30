package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.exceptions.InsufficientCoinsException;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditNoPwDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.UserService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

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
    @Autowired private AuthenticationManager authManager;

    private static String pw = "Password1";

    @BeforeAll
    public void setUpRepository() {
        var usr = userRepository.findByEmail("valid.email@gmail.com");
        if (usr.isPresent())
            userRepository.delete(usr.get());
    }

    @Test
    @Transactional
    public void createUser() {
        User newUser = userService.createUser(getUserDTO());
        userRepository.save(newUser);

        assertEquals(Set.of(groupRepository.findByName("Users").get()), newUser.getGroups());
        UsernamePasswordAuthenticationToken authInputToken =
                new UsernamePasswordAuthenticationToken(getUserDTO().getEmail(), pw);

        authManager.authenticate(authInputToken);
    }

    @Test
    @Transactional
    public void duplicateUser() {
        User newUser = userService.createUser(getUserDTO());
        userRepository.save(newUser);

        assertThrows(ResponseStatusException.class, () -> {userService.createUser(getUserDTO());});
    }

    @Test
    @Transactional
    public void invalidFieldUser(){
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                null
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformation(
                null, getUserDTO()
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("", "b", "valid.email@gmail.com", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("Admin", "b", "valid.email@gmail.com", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "", "valid.email@gmail.com", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", null, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "notAnEmail", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "notAn@email", pw, pw, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", pw, "different", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", "sh0rtPw", "sh0rtPw", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", "TooLongPassw0rd", "TooLongPassw0rd", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", "NoNumbers", "NoNumbers", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", "nouppercase1", "nouppercase1", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", "NOLOWER123", "NOLOWER123", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", pw, "AnotherPw2", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
                new UserEditDto("a", "b", "valid.email@gmail.com", pw, pw, -1)
        );});
        //Template
//        assertThrows(ResponseStatusException.class, () -> {userService.createUser(
//                new UserEditDto("a", "b", "valid.email@gmail.com", pw, pw, 0)
//        );});
    }

    @Test
    @Transactional
    public void invalidFieldUserNoPw(){
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                null, getUserNoPasswordDTO()
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), null
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("Admin", "b", "valid.email@gmail.com", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto(null, "b", "valid.email@gmail.com", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("a", null, "valid.email@gmail.com", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("a", "b", null, 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("a", "b", "notAnEmail", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("a", "b", "john.doe@uantwerpen.be", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("a", "b", "notAn@email", 0)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserInformationNoPw(
                getUser(), new UserEditNoPwDto("a", "b", "valid.email@gmail.com", -1)
        );});

        User newUser = userService.updateUserInformationNoPw(getUser(), new UserEditNoPwDto("a", "b", "valid.email@gmail.com", 10));
        assertEquals("a", newUser.getFirstName());
        assertEquals("b", newUser.getLastName());
        assertEquals("valid.email@gmail.com", newUser.getEmail());
        assertEquals(10, newUser.getImagineCoinBalance());
    }

    @Test
    @Transactional
    public void invalidFieldUserPw(){
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                null, getPasswords()
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                getUser(), new UserChangePasswordDTO("WrongPassword1", pw, pw)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                getUser(), new UserChangePasswordDTO(null, pw, pw)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                getUser(), new UserChangePasswordDTO(pw, null, pw)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                getUser(), new UserChangePasswordDTO(pw, pw, null)
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                getUser(), new UserChangePasswordDTO(pw, pw, "NotMatch1")
        );});
        assertThrows(ResponseStatusException.class, () -> {userService.updateUserPassword(
                getUser(), new UserChangePasswordDTO(pw, "notValid", "notValid")
        );});
        User old = getUser();
        userRepository.save(old);
        User updated = userService.updateUserPassword(old, new UserChangePasswordDTO(pw, "newPassword1", "newPassword1"));
        userRepository.save(updated);
        UsernamePasswordAuthenticationToken authInputToken =
                new UsernamePasswordAuthenticationToken(getUser().getEmail(), "newPassword1");

        authManager.authenticate(authInputToken);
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
    public void deleteNotExistingUser() {
        assertThrows(ResponseStatusException.class, () -> {userService.removeUserById(125L);});
    }



    @Test
    @Transactional
    public void removeCoins() throws InsufficientCoinsException{
        User user = new User("test3@test3.be", passwordEncoder.encode("test3"), "test3", "test3");
        user.setImagineCoinBalance(20.00);
        user = userRepository.save(user);
        Long userId = user.getId();
        userService.removeCoinsById(userId, 10.00);
        assertEquals(10.00, userRepository.findById(userId).get().getImagineCoinBalance());
    }
    @Test
    @Transactional
    public void removeCoinsAboveBalance() {
        User user = new User("test3@test3.be", passwordEncoder.encode("test3"), "test3", "test3");
        user.setImagineCoinBalance(20.00);
        user = userRepository.save(user);
        Long userId = user.getId();
        assertThrows(InsufficientCoinsException.class, () -> {userService.removeCoinsById(userId, 30.00);});
    }

    @Test
    @Transactional
    public void approveUser()
    {
        User user = new User("test3@test4.be", passwordEncoder.encode("test4"), "test4", "test4", false);
        user.addGroup(groupRepository.findByName("Pending").get());
        var a = groupRepository.findByName("Pending").get();
        userRepository.save(user);

        assertEquals(Set.of(groupRepository.findByName("Pending").get()), userRepository.findById(user.getId()).get().getGroups());
        userService.acceptUser(user.getId());
        assertEquals(Set.of(groupRepository.findByName("Users").get()), userRepository.findById(user.getId()).get().getGroups());
    }
    @Test
    @Transactional
    public void approveApprovedUser()
    {
        User user = getUser();
        userRepository.save(user);
        assertThrows(ResponseStatusException.class, () -> {userService.acceptUser(user.getId());});
    }
    @Test
    @Transactional
    public void approveNonExistingUser()
    {
        assertThrows(ResponseStatusException.class, () -> {userService.acceptUser(10L);});
    }

    private UserEditNoPwDto getUserNoPasswordDTO() {
        return new UserEditNoPwDto("John", "Doe", "j.d@gmail.com",0 );
    }

    private UserEditDto getUserDTO() {
        return new UserEditDto("John", "Doe", "j.d@gmail.com", pw, pw,0 );
    }
    private User getUser() {
        return new User("valid@gmail.com", passwordEncoder.encode(pw), "name", "lastName");
    }
    private UserChangePasswordDTO getPasswords() {
        return new UserChangePasswordDTO(pw, "newPassword1", "newPassword1");
    }
}
