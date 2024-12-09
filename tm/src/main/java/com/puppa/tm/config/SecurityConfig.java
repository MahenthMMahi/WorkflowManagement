package com.puppa.tm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractAuthenticationFilterConfigurer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class SecurityConfig {

    private final RequestMappingHandlerMapping requestMappingHandlerMapping;

    public SecurityConfig(RequestMappingHandlerMapping requestMappingHandlerMapping) {
        this.requestMappingHandlerMapping = requestMappingHandlerMapping;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        Set<String> publicPaths = getControllerUrls();

        http
                .csrf(AbstractHttpConfigurer::disable) // Disable CSRF
                .authorizeHttpRequests(auth -> {
                    // Permit all dynamically fetched URLs
                    publicPaths.forEach(path -> auth.requestMatchers(path).permitAll());
                    auth
                            .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll() // Permit Swagger URLs
                            .anyRequest().authenticated(); // All other requests require authentication
                })
                .formLogin(AbstractAuthenticationFilterConfigurer::permitAll) // Enable form login
                .httpBasic(basic -> {}); // Enable basic authentication

        return http.build();
    }

    private Set<String> getControllerUrls() {
        // Extract all URL patterns from controller mappings
        return requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
                .flatMap(mapping -> mapping.getPatternValues().stream())
                .collect(Collectors.toSet());
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
