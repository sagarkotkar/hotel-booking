package com.sagar.hotelbooking.service;

import com.sagar.hotelbooking.dto.RegisterRequest;
import com.sagar.hotelbooking.entity.AppUser;
import com.sagar.hotelbooking.entity.Role;
import com.sagar.hotelbooking.exception.BookingException;
import com.sagar.hotelbooking.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Account management. Login itself is handled by Spring Security
 * (see {@code AppUserDetailsService}); this service only creates accounts.
 */
@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    /**
     * @param users   repository for user accounts
     * @param encoder BCrypt encoder used to hash new passwords
     */
    public AuthService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    /**
     * Creates a new account with role {@link Role#USER}.
     *
     * <p>The unique constraint on {@code app_users.username} is the final safety net if two
     * people register the same name at the same instant.
     *
     * @param req validated username and plain-text password
     * @throws BookingException if the username is already taken ({@code 409 Conflict})
     */
    @Transactional
    public void register(RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new BookingException("Username already taken");
        }
        // Self-registered users are always plain USERs. Only the seeded admin is ADMIN.
        users.save(new AppUser(req.username(), encoder.encode(req.password()), Role.USER));
    }
}
