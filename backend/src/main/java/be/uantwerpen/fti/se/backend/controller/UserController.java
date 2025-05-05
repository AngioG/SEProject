package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.exceptions.InsufficientCoinsException;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.permissions.Permission;
import be.uantwerpen.fti.se.backend.model.purchases.Purchase;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditNoPwDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserGetDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.AuthService;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import be.uantwerpen.fti.se.backend.service.UserService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    UserRepository userRepository;

    @Autowired
    UserService userService;

    @Autowired
    private PermissionService permissionService;

    private final ModelMapper modelmapper = new ModelMapper();

    Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private AuthService authService;


    @GetMapping
    @PreAuthorize("hasAnyAuthority('see_users', 'see_users_project')")
    public Iterable<UserGetDto> getUsers() {
        logger.info("GET: /users");
        Group usersGroup = groupRepository.findByName("Users").orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User group does not exist"));
        return usersGroup.getUsers()
                .stream()
                .map(user -> modelmapper.map(user, UserGetDto.class))
                .toList();
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAuthority('manage_users')")
    public Iterable<UserGetDto> getPendingUsers() {
        logger.info("GET: /users/pending");
        Group usersGroup = groupRepository.findByName("Pending").orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pending group does not exist"));
        return usersGroup.getUsers()
                .stream()
                .map(user -> modelmapper.map(user, UserGetDto.class))
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('see_users', 'see_users_project')")
    public UserGetDto getUserById(@PathVariable Long id) {
        logger.info("GET: /users/{}", id);
        Group usersGroup = groupRepository.findByName("Users").orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User group does not exist"));
        User user = usersGroup.getUsers().stream().filter(u -> u.getId() == id).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return modelmapper.map(user, UserGetDto.class);
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasAuthority('manage_users')")
    public void acceptPendingUser(@PathVariable Long id) {
        logger.info("Post: /{}/accept", id);
        userService.acceptUser(id);
    }

    @PostMapping("/edit_with_password/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public void updateUser(@PathVariable Long id, @RequestBody UserEditDto user) throws ResponseStatusException{
        logger.info("POST: /users/edit_with_password/{}", id);
        User existingUser =userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformation(existingUser, user));
    }

    @PostMapping("/edit_without_password/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public void updateUserNoPw(@PathVariable Long id, @RequestBody UserEditNoPwDto user) throws ResponseStatusException{
        logger.info("POST: /users/edit_without_password/{}", id);
        User existingUser =userRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        userRepository.save(userService.updateUserInformationNoPw(existingUser, user));
    }

    @PutMapping("/new")
    @PreAuthorize("hasAuthority('manage_users')")
    public void createUser(@RequestBody UserEditDto user) throws ResponseStatusException {
        logger.info("PUT: /users/new");
        userRepository.save(userService.createUser(user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_users')")
    public void deleteUser(@PathVariable Long id) {
        logger.info("DELETE: /users/{}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if ("Admin".equalsIgnoreCase(user.getFirstName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete the admin user");
        }
        userService.removeUserById(id);
    }

    @GetMapping("/current")
    public UserGetDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No logged in user");

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));
        return modelmapper.map(user, UserGetDto.class);
    }

    @PostMapping("/current")
    public void updateCurrentUser(@RequestBody UserEditDto userData) throws ResponseStatusException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No logged in user");

        String email = authentication.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        if(!email.equals(userData.getEmail()) || !currentUser.isVerified()) {
            currentUser.setVerified(false);
            if(currentUser.getPreviousGroups().isEmpty()) {
                currentUser.setPreviousGroups(currentUser.getGroups().stream()
                        .map(Group::getId).collect(Collectors.toSet()));
                currentUser.setGroups(new HashSet<>());
            }
            authService.newValidationEmail(currentUser);
        }

        userRepository.save(userService.updateUserInformation(currentUser, userData ));
    }

    @PostMapping("/changePassword")
    public void changePassword(@RequestBody UserChangePasswordDTO passwords) throws ResponseStatusException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");

        String email = authentication.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        userRepository.save(userService.updateUserPassword(currentUser, passwords));
    }

    @GetMapping("/permissions")
    public Set<String> getMyPermissions(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        return permissionService.GetUserPermissions(user).stream().map(Permission::getName).collect(Collectors.toSet());
    }

    @PostMapping("removeCoins/{amount}")
    @PreAuthorize("hasAuthority('buy_products')")
    public void removeCoins(@PathVariable Double amount) {
        logger.info("POST: /users/removeCoins/{}", amount);

        // Get the user ID of the logged-in user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));
        Long userId = user.getId();
        if(amount < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot remove negative amount");
        try {
            userService.removeCoinsById(userId, amount);
        } catch(InsufficientCoinsException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "",e);
        }
    }

    /**
     * This method will update the visibility settings of the user
     * @param type use "project", to change the project visibility, "event" for event visibility
     * @param value the value for the setting, true or false
     */
    @PostMapping("/changeVisibility/{type}/{value}")
    public void changeVisibility(@PathVariable String type, @PathVariable boolean value)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");

        String email = authentication.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));


        if(Objects.equals(type, "project")) currentUser.setVisibleInProjects(value);
        else if (Objects.equals(type, "event")) currentUser.setVisibleInEvents(value);
        else return;
        userRepository.save(currentUser);
    }

    @GetMapping("/current/purchases")
    public Iterable<Purchase> getCurrentUserPurchases() {
        logger.info("GET: users/current/purchases");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        for (Purchase pur : user.getPurchases()) {
            System.out.println("Purchase: " + pur);
        }
        return user.getPurchases();
    }
    
    @PutMapping("/accept-gdpr")
    public void acceptGdpr() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No logged in user");
        }

        String email = authentication.getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        currentUser.setGdprAccepted(true);
        currentUser.setGdprAcceptedAt(java.time.LocalDateTime.now());
        userRepository.save(currentUser);
    }
}
