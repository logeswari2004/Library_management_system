package com.example.librarymanagement.security;

import com.example.librarymanagement.dto.ApiResponse;
import com.example.librarymanagement.entity.Student;
import com.example.librarymanagement.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.util.Collections;

@Configuration
public class ApplicationSecurityConfig {

    private final StudentRepository studentRepository;

    public ApplicationSecurityConfig(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); 
    }

    
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            if ("admin".equalsIgnoreCase(username)) {
                return new User(
                        "admin",
                        "admin123", 
                        Collections.singleton(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );
            }

            Student student = studentRepository.findByStudEmailIgnoreCase(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + username));

            return new User(
                    student.getStudEmail(),
                    student.getStudPass(), 
                    Collections.singleton(new SimpleGrantedAuthority("ROLE_USER"))
            );
        };
    }

    
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);

        authManagerBuilder
                .userDetailsService(userDetailsService())
                .passwordEncoder(passwordEncoder());

        return authManagerBuilder.build();
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/user/**").hasRole("USER")
                    .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> {
                ex.authenticationEntryPoint(customAuthEntryPoint());
                ex.accessDeniedHandler(customAccessDeniedHandler());
            })
            .httpBasic(basic -> {});

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint customAuthEntryPoint() {
        return (HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.AuthenticationException authException) -> {
            String authHeader = request.getHeader("Authorization");
            String message = (authHeader == null || authHeader.isEmpty())
                    ? "Authentication required. Please log in to access this resource."
                    : "Invalid username or password.";

            ApiResponse<Void> apiResponse = new ApiResponse<>(false, message, null);
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");
            new ObjectMapper().writeValue(response.getOutputStream(), apiResponse);
        };
    }

    @Bean
    public AccessDeniedHandler customAccessDeniedHandler() {
        return (HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) -> {
            ApiResponse<Void> apiResponse = new ApiResponse<>(false, "You do not have permission to perform this action.", null);
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");
            new ObjectMapper().writeValue(response.getOutputStream(), apiResponse);
        };
    }
}
