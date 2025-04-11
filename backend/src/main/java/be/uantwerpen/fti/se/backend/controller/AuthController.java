package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.users.dto.UserLoginDTO;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.security.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.logging.Logger;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserRepository userRepository;
    @Autowired private JWTUtil jwtUtil;
    @Autowired private AuthenticationManager authManager;

    Logger logger = Logger.getLogger(EventController.class.getName());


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
}