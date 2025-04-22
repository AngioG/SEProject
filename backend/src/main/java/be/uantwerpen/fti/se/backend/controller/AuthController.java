package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserChangePasswordDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserEditDto;
import be.uantwerpen.fti.se.backend.model.users.dto.UserIdDTO;
import be.uantwerpen.fti.se.backend.model.users.dto.UserLoginDTO;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.security.JWTUtil;
import be.uantwerpen.fti.se.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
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
            logger.info(body.getEmail() + body.getPassword());
            authManager.authenticate(authInputToken);
            logger.info("AA");
            var user = userRepository.findByEmail(body.getEmail());
            logger.info("AAA");
            if(user.isEmpty())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong email or password");
            logger.info("AAAA");
            String token = jwtUtil.generateToken(user.get());
            logger.info("AAAAA");
            return Collections.singletonMap("jwt-token", token);
        } catch (NoSuchElementException e){
            logger.info("B");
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
            authService.forgotPassword(user);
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

    @PutMapping("/register")
    public void register(@RequestBody UserEditDto userInfo){
        logger.info("POST: /register");
        User user = authService.register(userInfo);
        userRepository.save(user);
    }

    @PostMapping("/newVerificationEmail")
    public void newVerificationEmail(@RequestBody UserIdDTO userId){
        logger.info("POST: /newVerificationEmail");
        User user = userRepository.findById(userId.getId()).orElse(null);
        if(user == null || user.isVerified())
            return;
        authService.newValidationEmail(user);
        userRepository.save(user);
    }

    @PostMapping("/validateEmail/{token}")
    public void validateEmail(@PathVariable String token){
        logger.info("POST: /validateEmail");

        authService.verifyEmail(token);
    }

    @GetMapping("/validateEmail")
    public void newValidationEmail(@RequestBody UserLoginDTO body){
        logger.info("GET: /validateEmail");
        if(!body.getPassword().equals("generateValidationEmail"))
            return;
        User user = userRepository.findByEmail(body.getEmail()).orElse(null);
        if(user == null) {
            logger.info("GET: /validateEmail user not found");
            return;
        }

        try{
            authService.newValidationEmail(user);
            logger.info("GET: /validateEmail successful");
        }catch(Exception e){
            logger.info("GET: /validateEmail failed" + e.getMessage());
        }
    }
}