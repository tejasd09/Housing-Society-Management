package com.societyManagement.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


@Configuration
@EnableMethodSecurity(prePostEnabled = true) //Enable @PReAuthorize
@RequiredArgsConstructor
public class SecurityConfig {


    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf->csrf.disable())
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers(
                                        "/swagger-ui/**",
                                        "/v3/api-docs/**",
                                        "/swagger-ui.html",
                                        "/auth/**",
                                        "/swagger-resources/**",
                                        "/webjars/**"
                                        ).permitAll()
                                .requestMatchers("/user/signup","/user/login").permitAll()
                        // Allow unauthenticated GETs to /flats/**
                        .requestMatchers(HttpMethod.GET, "/flats/**").permitAll()

                        // Require auth for POST, PUT, DELETE to /flats/**
                        .requestMatchers(HttpMethod.POST, "/flats/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/flats/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/flats/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/feedbacks/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,"/security/log").hasRole("SECURITY")
                        .requestMatchers(HttpMethod.GET,"/security/**").hasAnyRole("SECURITY","ADMIN")
                        .requestMatchers(HttpMethod.POST,"/emails/to-admin").hasAnyAuthority("role_security","role_resident")
                        .requestMatchers(HttpMethod.POST,"/emails/broadcast").hasAuthority("role_admin")
                        .requestMatchers(HttpMethod.POST,"/emails/monthly-reminder").hasAuthority("role_admin")
                        .requestMatchers(HttpMethod.POST,"/emails/monthly-reminder").hasAuthority("role_admin")
                        .requestMatchers(HttpMethod.POST, "/payments/**").hasAuthority("role_resident")



                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config ) throws Exception {
        return config.getAuthenticationManager();
    }
}
