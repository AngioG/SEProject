package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.users.SecureToken;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.service.MailService.MailService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MailService mailService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public void generateOTP(User user) throws MessagingException {
        if(user == null)
            return;
        SecureToken secureToken = new SecureToken(user);
        user.setToken(secureToken);
        userRepository.save(user);

        mailService.sendForgotPassword(secureToken);

    }

    public User resetUserPassword(UserChangePasswordDTO passwords) {

        if (!passwords.getNewPassword().equals(passwords.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        List<User> users = (List<User>)userRepository.findAll();

        User user = null;

        for (User u : users) {
            if(u.getToken() == null)
                continue;
            if(u.getToken().getExpiresAt().isAfter(LocalDateTime.now().plusHours(23)))
            {
                u.setToken(null);
                userRepository.save(u);
                continue;
            }
            if(u.getToken().getToken().equals(passwords.getOldPassword()) && u.getToken().getExpiresAt().isAfter(LocalDateTime.now()))
                user = u;
            if(u.getToken().getToken().equals(passwords.getOldPassword()) && u.getToken().getExpiresAt().isBefore(LocalDateTime.now()))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Access token expired");
        }

        if(user != null) {
            user.setPassword(passwordEncoder.encode(passwords.getNewPassword()));
            user.setToken(null);
            try {
                mailService.sendResetSuccessful(user);
            }catch (MessagingException e) {

            }
            return user;
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Access token does not exist");
    }
}
