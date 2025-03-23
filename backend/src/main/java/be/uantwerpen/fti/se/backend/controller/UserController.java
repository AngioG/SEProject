package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditNoPwDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.UserService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    UserService userService;

    private final ModelMapper modelmapper = new ModelMapper();

    Logger logger = LoggerFactory.getLogger(UserController.class);

    // Fetch all users (Admin Access)
    @GetMapping
    @PreAuthorize("hasAuthority('see_users')")
    public ResponseEntity<List<UserGetDto>> getUsers() {
        logger.info("GET: /users");
        List<User> users = (List<User>) userRepository.findAll();
        List<UserGetDto> userDtos = users.stream()
                .map(user -> modelmapper.map(user, UserGetDto.class))
                .toList();
        return ResponseEntity.ok(userDtos);
    }

    // Fetch a user by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('see_users')")
    public ResponseEntity<UserGetDto> getUserById(@PathVariable Long id) {
        logger.info("GET: /users/{}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        UserGetDto userDto = modelmapper.map(user, UserGetDto.class);
        return ResponseEntity.ok(userDto);
    }

    // Update user information with password
    @PostMapping("/edit_with_password/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody UserEditDto user) {
        logger.info("POST: /users/edit_with_password/{}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformation(existingUser, user));
        return ResponseEntity.ok("User updated successfully");
    }

    // Update user information without password
    @PostMapping("/edit_without_password/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public ResponseEntity<String> updateUserNoPw(@PathVariable Long id, @RequestBody UserEditNoPwDto user) {
        logger.info("POST: /users/edit_without_password/{}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformationNoPw(existingUser, user));
        return ResponseEntity.ok("User updated successfully");
    }

    // Create a new user
    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_users')")
    public ResponseEntity<String> createUser(@RequestBody UserEditDto user) {
        logger.info("PUT: /users/new");
        User newUser = new User();
        userRepository.save(userService.updateUserInformation(newUser, user));
        return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully");
    }

    // Delete a user by ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        logger.info("DELETE: /users/{}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if ("Admin".equalsIgnoreCase(user.getFirstName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete the admin user");
        }
        userService.removeUserById(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    // Fetch the currently logged-in user
    @GetMapping("/current")
    public ResponseEntity<UserGetDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // No logged-in user
        }

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        UserGetDto userDto = modelmapper.map(user, UserGetDto.class);
        return ResponseEntity.ok(userDto);
    }

    // Update the currently logged-in user's information
    @PostMapping("/current")
    public ResponseEntity<String> updateCurrentUser(@RequestBody UserEditDto userData) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No logged in user");
        }

        String email = authentication.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        userRepository.save(userService.updateUserInformation(currentUser, userData));
        return ResponseEntity.ok("User information updated successfully");
    }

    // Change the currently logged-in user's password
    @PostMapping("/changePassword")
    public ResponseEntity<String> changePassword(@RequestBody UserChangePasswordDTO passwords) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("No logged in user");
        }

        String email = authentication.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        userRepository.save(userService.updateUserPassword(currentUser, passwords));
        return ResponseEntity.ok("Password changed successfully");
    }
}
