package be.uantwerpen.fti.se.backend.security.SecurityConfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Profile("PROD")
public class ProdSecurityConfig extends SecurityConfig {

    @Bean
    @Override
    public SecurityFilterChain configure(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(requests -> {
            requests.requestMatchers("/auth/**").permitAll();
            requests.requestMatchers("/users/accept-gdpr").authenticated(); // allow PUT on GDPR
            requests.requestMatchers("/websites").anonymous();
            requests.requestMatchers("/image/**").permitAll();
            requests.requestMatchers("/error").anonymous();
            requests.anyRequest().authenticated();
        });
        return super.configure(http);
    }
}