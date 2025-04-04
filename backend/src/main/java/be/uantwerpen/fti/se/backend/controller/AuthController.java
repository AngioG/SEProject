package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserLoginDTO;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.security.JWTUtil;
import be.uantwerpen.fti.se.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.logging.Logger;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserRepository userRepository;
    @Autowired private AuthService authService;
    @Autowired private JWTUtil jwtUtil;
    @Autowired private AuthenticationManager authManager;

    Logger logger = Logger.getLogger(AuthController.class.getName());


    @PostMapping("/login")
    public Map<String, String> loginHandler(@RequestBody UserLoginDTO body){
        logger.info("POST: /login");
        try {
            UsernamePasswordAuthenticationToken authInputToken =
                    new UsernamePasswordAuthenticationToken(body.getEmail(), body.getPassword());

            authManager.authenticate(authInputToken);
            var user = userRepository.findByEmail(body.getEmail());
            if(user.isEmpty())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong email or password");
            String token = jwtUtil.generateToken(user.get());

            return Collections.singletonMap("jwt-token", token);
        } catch (NoSuchElementException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong email or password");
        }
    }

    @PostMapping("/OTP")
    public void generateOTP(@RequestBody UserLoginDTO body){
        logger.info("POST: /OTP");
        if(!body.getPassword().equals("generateOTP"))
            return;
        User user = userRepository.findByEmail(body.getEmail()).orElse(null);
        if(user == null) {
            logger.info("POST: /OTP user not found");
            return;
        }

        try{
            authService.generateOTP(user);
            logger.info("POST: /OTP successful");
    }catch(Exception e){
            logger.info("POST: /OTP failed" + e.getMessage());
        }
    }

    @PostMapping("/resetPassword")
    public void resetPassword(@RequestBody UserChangePasswordDTO passwords){
        logger.info("POST: /resetPassword");

        User user = authService.resetUserPassword(passwords);
        if(user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        userRepository.save(user);
    }
}