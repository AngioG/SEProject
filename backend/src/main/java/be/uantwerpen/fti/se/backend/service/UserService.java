package be.uantwerpen.fti.se.backend.service;


import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditNoPwDto;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired private AuthenticationManager authManager;


    private final ModelMapper modelmapper = new ModelMapper();

    public User updateUserInformation(User oldUser, UserEditDto newUser) {
        if (newUser.getFirstName() != null) {
            oldUser.setFirstName(newUser.getFirstName());
        }
        if (newUser.getLastName() != null) {
            oldUser.setLastName(newUser.getLastName());
        }
        if (newUser.getEmail() != null && !newUser.getEmail().equals("")) {
            // Check if email is already in use
            if (userRepository.findByEmail(newUser.getEmail()).isPresent() && !oldUser.getEmail().equals(newUser.getEmail())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
            }
            oldUser.setEmail(newUser.getEmail());
        }

        if (newUser.getPassword() != null) {
            if (!newUser.getPassword().equals(newUser.getRepeatPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
            }
            oldUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        }

        oldUser.setImagineCoinBalance(newUser.getImagineCoinBalance());

        return oldUser;
    }

    public User updateUserInformationNoPw(User oldUser, UserEditNoPwDto newUser) {
        if (newUser.getFirstName() != null) {
            oldUser.setFirstName(newUser.getFirstName());
        }
        if (newUser.getLastName() != null) {
            oldUser.setLastName(newUser.getLastName());
        }
        if (newUser.getEmail() != null && !newUser.getEmail().equals("")) {
            // Check if email is already in use
            if (userRepository.findByEmail(newUser.getEmail()).isPresent() && !oldUser.getEmail().equals(newUser.getEmail())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
            }
            oldUser.setEmail(newUser.getEmail());
        }

        oldUser.setImagineCoinBalance(newUser.getImagineCoinBalance());

        return oldUser;
    }

    public User updateUserPassword(User oldUser, UserChangePasswordDTO passwords) {
            if (!passwords.getNewPassword().equals(passwords.getConfirmPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
            }

        try {
            UsernamePasswordAuthenticationToken authInputToken =
                    new UsernamePasswordAuthenticationToken(oldUser.getEmail(), passwords.getOldPassword());
            authManager.authenticate(authInputToken);
        }
        catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password not correct");
        }


        oldUser.setPassword(passwordEncoder.encode(passwords.getNewPassword()));

        return oldUser;
    }
}
