package be.uantwerpen.fti.se.backend.security;

import be.uantwerpen.fti.se.backend.model.Role;
import be.uantwerpen.fti.se.backend.model.users.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class JWTUtil {


    @Value("${jwt_secret}")
    private String secret;

    /**
     * Generates a JWT token for the given user.
     *
     * @param user the user for whom the token is generated
     * @return the JWT token as a String
     * @throws IllegalArgumentException if an illegal argument is passed
     * @throws JWTCreationException if an error occurs while creating the token
     */
    public String generateToken(User user) throws IllegalArgumentException, JWTCreationException {
        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .toList();

        return JWT.create()
                .withSubject("User Details")
                .withClaim("email", user.getEmail())
                .withClaim("roles", roles)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // Token expires in 24 hours
                .withIssuer("UA_FTI_SE_BACKEND")
                .sign(Algorithm.HMAC256(secret));
    }

    /**
     * Validates the given JWT token and retrieves the subject (email).
     *
     * @param token the JWT token
     * @return the email extracted from the token
     * @throws JWTVerificationException if token validation fails
     */
    public String validateTokenAndRetrieveSubject(String token) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                .withSubject("User Details")
                .withIssuer("UA_FTI_SE_BACKEND")
                .build();

        DecodedJWT jwt = verifier.verify(token);
        return jwt.getClaim("email").asString();
    }
}
