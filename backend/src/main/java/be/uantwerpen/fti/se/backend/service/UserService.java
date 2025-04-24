package be.uantwerpen.fti.se.backend.service;


import be.uantwerpen.fti.se.backend.exceptions.InsufficientCoinsException;
import be.uantwerpen.fti.se.backend.model.events.Event;
import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.projects.Project;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditNoPwDto;
import be.uantwerpen.fti.se.backend.repository.EventRepository;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.ProjectRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authManager;

    public User createUser(UserEditDto userEditDto) {
        User newUser = updateUserInformation(new User(), userEditDto);
        Group users = groupRepository.findByName("Users").orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unexpected error"));
        users.addUser(newUser);
        newUser.addGroup(users);
        groupRepository.save(users);

        return newUser;
    }

    public User updateUserInformation(User oldUser, UserEditDto newUser) {
        if (oldUser == null || newUser == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User cannot be null");
        if (newUser.getFirstName() == null || newUser.getFirstName().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required");
        if (newUser.getFirstName().equals("Admin") || (oldUser.getFirstName() != null && oldUser.getFirstName().equals("Admin"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (newUser.getLastName() == null || newUser.getLastName().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last name is required");
        if (newUser.getEmail() == null || newUser.getEmail().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        if (!validateEmail(newUser.getEmail()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is not valid");
        // Check if email is already in use
        if (userRepository.findByEmail(newUser.getEmail()).isPresent() && !oldUser.getEmail().equals(newUser.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        }

        if (newUser.getPassword() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        if (!validatePassword(newUser.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords not valid");
        if (!newUser.getPassword().equals(newUser.getRepeatPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        if (newUser.getImagineCoinBalance() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Imagine coin balance is required");

        oldUser.setFirstName(newUser.getFirstName());
        oldUser.setLastName(newUser.getLastName());
        oldUser.setEmail(newUser.getEmail());
        oldUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        oldUser.setImagineCoinBalance(newUser.getImagineCoinBalance());

        return oldUser;
    }

    public User updateUserInformationNoPw(User oldUser, UserEditNoPwDto newUser) {
        if (oldUser == null || newUser == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User cannot be null");
        if (newUser.getFirstName() == null || newUser.getFirstName().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required");
        if (newUser.getFirstName().equals("Admin") || (oldUser.getFirstName() != null && oldUser.getFirstName().equals("Admin"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (newUser.getLastName() == null || newUser.getLastName().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last name is required");
        if (newUser.getEmail() == null || newUser.getEmail().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        if (!validateEmail(newUser.getEmail()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is not valid");
        // Check if email is already in use
        if (userRepository.findByEmail(newUser.getEmail()).isPresent() && !oldUser.getEmail().equals(newUser.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        }

        if (newUser.getImagineCoinBalance() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Imagine coin balance is required");

        oldUser.setFirstName(newUser.getFirstName());
        oldUser.setLastName(newUser.getLastName());
        oldUser.setEmail(newUser.getEmail());
        oldUser.setImagineCoinBalance(newUser.getImagineCoinBalance());

        return oldUser;
    }

    public User updateUserPassword(User oldUser, UserChangePasswordDTO passwords) {
        if(oldUser == null || passwords == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User cannot be null");

        if(passwords.getNewPassword() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        if(passwords.getConfirmPassword() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        if(passwords.getOldPassword() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");

        if (!validatePassword(passwords.getNewPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords not valid");

        if (!passwords.getNewPassword().equals(passwords.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        try {
            UsernamePasswordAuthenticationToken authInputToken =
                    new UsernamePasswordAuthenticationToken(oldUser.getEmail(), passwords.getOldPassword());
            authManager.authenticate(authInputToken);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password not correct");
        }


        oldUser.setPassword(passwordEncoder.encode(passwords.getNewPassword()));

        return oldUser;
    }

    public void removeUserById(Long id) {
        if (userRepository.findById(id).isPresent()) {
            // Remove the user from all groups
            Iterable<Group> groups = groupRepository.findAll();
            for (Group group : groups) {
                List<User> users = group.getUsers();
                users.removeIf(item -> item.getId() == id);
                group.setUsers(users);
                groupRepository.save(group);
            }
            // Remove the user from all events
            Iterable<Event> events = eventRepository.findAll();
            for (Event event : events) {
                Set<User> participants = event.getParticipants();
                participants.removeIf(item -> item.getId() == id);
                event.setParticipants(participants);
                eventRepository.save(event);
            }
            // Remove the user from all projects
            Iterable<Project> projects = projectRepository.findAll();
            for (Project project : projects) {
                Set<User> contributors = project.getContributors();
                contributors.removeIf(item -> item.getId() == id);
                project.setContributors(contributors);
                projectRepository.save(project);
            }
            // Remove the user from the user database
            userRepository.deleteById(id);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User does not exist");
        }
    }

    public void removeCoinsById(Long id, double amount) throws InsufficientCoinsException {
        Optional<User> userOptional = userRepository.findById(id);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.removeCoins(amount);
            userRepository.save(user);
        }
    }

    public void acceptUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User does not exist"));

        Group pending = groupRepository.findByName("Pending")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pending group does not exist"));
        Group users = groupRepository.findByName("Users")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pending group does not exist"));
        if (!user.getGroups().contains(pending))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User was already accepted");
        if (user.getGroups().contains(users)) {
            user.removeGroup(pending);
            pending.removeUser(user);
            userRepository.save(user);
            groupRepository.save(pending);

            return;
        }

        user.removeGroup(pending);
        pending.removeUser(user);
        groupRepository.save(pending);

        user.addGroup(users);
        users.addUser(user);
        userRepository.save(user);
        groupRepository.save(users);
    }

    public boolean validatePassword(String password) {
        if (password == null)
            return false;

        if (password.length() < 8)
            return false;

        if (password.length() > 14)
            return false;

        if (!password.matches(".*\\d.*"))
            return false;

        if (!password.matches(".*[a-z].*"))
            return false;

        if (!password.matches(".*[A-Z].*"))
            return false;

        return true;
    }

    private boolean validateEmail(String email){
        return Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE)
                .matcher(email)
                .matches();
    }
}
