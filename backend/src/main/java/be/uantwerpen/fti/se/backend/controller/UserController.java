package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditNoPwDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.UserService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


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
    public Iterable<UserGetDto> getUsers() {
        logger.info("GET: /users");
        return ((List<User>)userRepository.findAll())
                .stream()
                .map(user -> modelmapper.map(user, UserGetDto.class))
                .toList();
    }

    @GetMapping("/{id}")
    public UserGetDto getUserById(@PathVariable Long id) {
        logger.info("GET: /users/{}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return modelmapper.map(user, UserGetDto.class);
    }

    @PostMapping("/edit_with_password/{id}")
    public void updateUser(@PathVariable Long id, @RequestBody UserEditDto user) throws ResponseStatusException{
        logger.info("POST: /users/edit_with_password/{}", id);
        User existingUser =userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformation(existingUser, user));
    }

    @PostMapping("/edit_without_password/{id}")
    public void updateUserNoPw(@PathVariable Long id, @RequestBody UserEditNoPwDto user) throws ResponseStatusException{
        logger.info("POST: /users/edit_without_password/{}", id);
        User existingUser =userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformationNoPw(existingUser, user));
    }

    @PutMapping("/new")
    public void createUser(@RequestBody UserEditDto user) throws ResponseStatusException {
        logger.info("PUT: /users/new");
        User newUser = new User();
        userRepository.save(userService.updateUserInformation(newUser, user));
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        logger.info("DELETE: /users/{}", id);
        if(userRepository.findById(id).isPresent()) {
            userRepository.deleteById(id);
        } else{
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User does not exist");
        }
    }
}
