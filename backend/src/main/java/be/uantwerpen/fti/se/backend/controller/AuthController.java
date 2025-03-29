package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.model.users.dto.UserLoginDTO;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import be.uantwerpen.fti.se.backend.security.JWTUtil;
import be.uantwerpen.fti.se.backend.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private PermissionService permissionService;

    // POST: Login handler with exception handling and ResponseEntity
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginHandler(@RequestBody UserLoginDTO body) {
        try {
            // Create an authentication token using provided credentials
            UsernamePasswordAuthenticationToken authInputToken =
                    new UsernamePasswordAuthenticationToken(body.getEmail(), body.getPassword());

            // Authenticate the token
            authManager.authenticate(authInputToken);

            // Fetch the user by email
            User user = userRepository.findByEmail(body.getEmail())
                    .orElseThrow(() -> new RuntimeException("Invalid Login Credentials"));

            // Generate a JWT token for the authenticated user
            String token = jwtUtil.generateToken(user);

            // Return the token in the response
            Map<String, String> response = Collections.singletonMap("jwt-token", token);
            return ResponseEntity.ok(response);  // 200 OK with the JWT token
        } catch (RuntimeException e) {
            // Catch invalid login credentials
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Collections.singletonMap("error", "Invalid Login Credentials"));  // 401 Unauthorized
        } catch (Exception e) {
            // Catch any other exceptions (e.g., server errors)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "An error occurred during login: " + e.getMessage()));  // 500 Internal Server Error
        }
    }

}
