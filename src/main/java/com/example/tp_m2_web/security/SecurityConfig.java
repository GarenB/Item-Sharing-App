package com.example.tp_m2_web.security;

import com.example.tp_m2_web.service.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Autowired;

@Configuration
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .csrf(csrf -> csrf.disable())

                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/announcements/**").permitAll()
                        .requestMatchers("/api/announcements/**").authenticated()
                        .requestMatchers("/announcements/new").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/bundles/**").permitAll()
                        .requestMatchers("/api/bundles/**").authenticated()
                        .requestMatchers("/bundles/new").authenticated()
                        .requestMatchers("/login").authenticated()
                        .requestMatchers("/announcements/edit/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/searches/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/searches/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/searches/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/searches/**").authenticated()
                        .requestMatchers("/api/messages/**").authenticated()
                        .requestMatchers("/messages/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/*/favorites/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").authenticated()
                        .anyRequest().permitAll())
                .userDetailsService(userDetailsServiceImpl)
                .httpBasic(httpBasic -> {
                });

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}