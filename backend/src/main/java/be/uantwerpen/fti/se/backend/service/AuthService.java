package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.groups.Group;
import be.uantwerpen.fti.se.backend.model.users.SecureToken;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.repository.GroupRepository;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.MailService.MailService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MailService mailService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserService userService;
    @Autowired
    private GroupRepository groupRepository;

    private User generateOTP(User user){
        if(user == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User cannot be null");
        SecureToken secureToken = new SecureToken(user);
        user.setToken(secureToken);

        return user;
    }

    private User getUserFromToken(String token){
        User user = null;

        List<User> users = (List<User>)userRepository.findAll();

        for (User u : users) {
            if(!u.isVerified() && u.getRegisteredOn().isBefore(LocalDateTime.now().minusHours(36)))
            {
                userRepository.delete(u);
                continue;
            }
            if(u.getToken() == null)
                continue;
            if(u.getToken().getExpiresAt().plusHours(23).isBefore(LocalDateTime.now()))
            {
                u.setToken(null);
                userRepository.save(u);
                continue;
            }
            if(u.getToken().getToken().equals(token) && u.getToken().getExpiresAt().isAfter(LocalDateTime.now()))
                user = u;
            if(u.getToken().getToken().equals(token) && u.getToken().getExpiresAt().isBefore(LocalDateTime.now()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Access token expired");
        }

        return user;
    }

    public void forgotPassword(User user) throws MessagingException {
        user = generateOTP(user);
        userRepository.save(user);
        SecureToken secureToken = user.getToken();

        if(secureToken == null)
            return;

        mailService.sendForgotPassword(secureToken);
    }


    public User resetUserPassword(UserChangePasswordDTO passwords) {
        if(passwords == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter cannot be null");


        if (!passwords.getNewPassword().equals(passwords.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        User user = getUserFromToken(passwords.getOldPassword());

        if(user != null) {
            if(userService.validatePassword(passwords.getNewPassword())) {
                user.setPassword(passwordEncoder.encode(passwords.getNewPassword()));
                user.setToken(null);

                try {
                    mailService.sendResetSuccessful(user);
                } catch (MessagingException e) {

                }
                return user;
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords too simple");
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Access token does not exist");
    }

    public User register(UserEditDto userInfo){
        if(userInfo == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User cannot be null");
        if(userInfo.getFirstName() == null || userInfo.getFirstName().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User name cannot be null");
        if(userInfo.getFirstName().equals("Admin"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User name not valid");
        if(userInfo.getLastName() == null || userInfo.getLastName().isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User last name cannot be null");
        if(userInfo.getEmail() == null || !userInfo.getEmail().toUpperCase().matches("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email address is invalid");
        if(userInfo.getPassword() == null || !userInfo.getPassword().equals(userInfo.getRepeatPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        if(!userService.validatePassword(userInfo.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords is too simple");

        User user =  new User(userInfo.getEmail(), passwordEncoder.encode(userInfo.getPassword()), userInfo.getFirstName(), userInfo.getLastName(), false);


        return newValidationEmail(user);
    }

    public User newValidationEmail(User user) {
        user = generateOTP(user);
        SecureToken secureToken = user.getToken();
        if(secureToken == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

        try {
            if(user.getRegisteredOn().isAfter(LocalDateTime.now().minusHours(12)))
                mailService.sendRegisterEmail(secureToken);
            else
                mailService.sendValidateEmail(secureToken);
        }catch (MessagingException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email address is invalid");
        }

        return user;
    }

    public void verifyEmail(String token){
        User user = getUserFromToken(token);
        if(user == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Token does not exists");
        if(user.getPreviousGroups().isEmpty())
        {
            Group pendingUsers = groupRepository.findByName("Pending").
                    orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pending group does not exist"));

            user.addGroup(pendingUsers);
            pendingUsers.addUser(user);
            groupRepository.save(pendingUsers);
        }
        else
        {
            Set<Long> previousGroups = new HashSet<Long>(user.getPreviousGroups());
            for(Long id : previousGroups)
            {
                Group group = groupRepository.findById(id).orElse(null);
                if(group == null)
                    continue;

                user.addGroup(group);
                group.addUser(user);
                groupRepository.save(group);
            }
            user.setPreviousGroups(new HashSet<>());
        }

        user.setToken(null);
        user.setVerified(true);
        userRepository.save(user);
    }
}
