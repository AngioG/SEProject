package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.Permission;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.UserService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    UserService userService;

    private final ModelMapper modelmapper = new ModelMapper();

    Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping
    @PreAuthorize("hasAuthority('see_users')")
    public Iterable<UserGetDto> getUsers() {
        logger.info("GET: /users");
        return ((List<User>)userRepository.findAll())
                .stream()
                .map(user -> modelmapper.map(user, UserGetDto.class))
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('see_users')")
    public UserGetDto getUserById(@PathVariable Long id) {
        logger.info("GET: /users/{}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return modelmapper.map(user, UserGetDto.class);
    }

    @PostMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public void updateUser(@PathVariable Long id, @RequestBody UserEditDto user) throws ResponseStatusException{
        logger.info("POST: /users/{}", id);
        User existingUser =userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformation(existingUser, user));
    }

    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_users')")
    public void createUser(@RequestBody UserEditDto user) throws ResponseStatusException {
        logger.info("PUT: /users/new");
        User newUser = new User();
        userRepository.save(userService.updateUserInformation(newUser, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public void deleteUser(@PathVariable Long id) {
        logger.info("DELETE: /users/{}", id);
        if(userRepository.findById(id).isPresent()) {
            userRepository.deleteById(id);
        } else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User does not exist");
        }
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('see_permissions')")
    public List<Permission> getUserPermissions(@PathVariable long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return user.getGroups().stream()
                .flatMap(group -> group.getPermissions().stream()).collect(Collectors.toList());
    }
}
