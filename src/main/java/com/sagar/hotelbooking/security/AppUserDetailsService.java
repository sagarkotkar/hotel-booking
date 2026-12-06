package com.sagar.hotelbooking.security;

import com.sagar.hotelbooking.repository.AppUserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Tells Spring Security how to load a user (and their role) from our DB.
 *
 * <p>Because this is the only {@link UserDetailsService} bean, Spring Boot wires it into
 * HTTP Basic authentication automatically. On every request Spring Security:
 * <ol>
 *   <li>decodes the {@code Authorization: Basic ...} header,</li>
 *   <li>calls {@link #loadUserByUsername} to fetch the stored BCrypt hash and role,</li>
 *   <li>checks the supplied password against the hash with the {@code PasswordEncoder} bean.</li>
 * </ol>
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository users;

    /** @param users repository to look accounts up in */
    public AppUserDetailsService(AppUserRepository users) { this.users = users; }

    /**
     * Loads an account and adapts it to Spring Security's {@link UserDetails}.
     *
     * @param username login name from the request
     * @return the user's name, password hash and authorities
     * @throws UsernameNotFoundException if no such user exists (results in {@code 401})
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var u = users.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRole().name()) // becomes authority "ROLE_ADMIN" / "ROLE_USER"
                .build();
    }
}
