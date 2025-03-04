package be.uantwerpen.fti.se.backend.security;

import be.uantwerpen.fti.se.backend.model.Permission;
import be.uantwerpen.fti.se.backend.model.users.User;
import be.uantwerpen.fti.se.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class SEUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        Optional<User> userRes = userRepository.findByEmail(email);
        if (userRes.isEmpty())
            throw new UsernameNotFoundException("Could not findUser with email = " + email);
        User user = userRes.get();
        // Get list of user privileges
        Set<Permission> privileges = user.getRoles().stream()
                .flatMap(role -> role.getPrivileges().stream()).collect(Collectors.toSet());
        Set<SimpleGrantedAuthority> grantedAuthorities = privileges.stream()
                .map(privilege -> new SimpleGrantedAuthority(privilege.getName())).collect(Collectors.toSet());
        return new org.springframework.security.core.userdetails.User(
                email,
                user.getPassword(),
                grantedAuthorities);
        // For now, bypass privileges and just give the user a default role
        /*Set<SimpleGrantedAuthority> grantedAuthorities = new HashSet<>();
        grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_USER")); // All users get this role

        return new org.springframework.security.core.userdetails.User(
                email,
                user.getPassword(),
                grantedAuthorities);
    }
         */
    }
}

