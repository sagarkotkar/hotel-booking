package com.sagar.hotelbooking.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration.
 *
 * <p>Authentication is <b>stateless HTTP Basic</b>: no login form, no session cookie; the
 * client sends its credentials with every request. Users are loaded by
 * {@link AppUserDetailsService} and passwords are checked with BCrypt.
 *
 * <p>Authorization happens on two layers:
 * <ol>
 *   <li><b>URL rules</b> in {@link #filterChain} — coarse, checked before any controller runs;</li>
 *   <li><b>Method rules</b> via {@code @PreAuthorize} on controller methods
 *       (enabled by {@link EnableMethodSecurity}) — defence in depth.</li>
 * </ol>
 * Ownership checks ("can only cancel your own booking") live in the service layer.
 */
@Configuration
@EnableMethodSecurity // enables @PreAuthorize on methods
public class SecurityConfig {

    /**
     * Defines the HTTP security rules.
     *
     * <p>{@code requestMatchers} rules are evaluated <b>top to bottom and the first match
     * wins</b>, so the public {@code GET /api/rooms/**} rule must stay above the admin-only
     * {@code /api/rooms/**} rule.
     *
     * @param http Spring Security's builder
     * @return the configured filter chain
     * @throws Exception if the configuration is invalid
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // OK for a stateless REST API
                .headers(h -> h.frameOptions(f -> f.sameOrigin())) // lets the H2 console render
                // Never create an HTTP session; each request authenticates on its own.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public: sign-up and the H2 dev console
                        .requestMatchers("/api/auth/register", "/h2-console/**").permitAll()
                        // Public: API documentation
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        // Public: the static single-page frontend and Spring's error page
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**", "/favicon.ico", "/error").permitAll()
                        // Public: anyone may browse rooms
                        .requestMatchers(HttpMethod.GET, "/api/rooms/**").permitAll()
                        .requestMatchers("/api/rooms/**").hasRole("ADMIN")     // POST/PUT/DELETE rooms
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/bookings/**").hasAnyRole("USER", "ADMIN")
                        // Everything else (e.g. /api/auth/me) just needs a valid login
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    /**
     * Password hashing algorithm used both when storing passwords (registration, seeding)
     * and when verifying them at login. BCrypt is salted and deliberately slow, which makes
     * brute-forcing stolen hashes expensive.
     *
     * @return a BCrypt encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
