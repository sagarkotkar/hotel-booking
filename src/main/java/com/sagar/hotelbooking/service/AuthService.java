package com.sagar.hotelbooking.service;

import com.sagar.hotelbooking.dto.RegisterRequest;
import com.sagar.hotelbooking.entity.AppUser;
import com.sagar.hotelbooking.entity.Role;
import com.sagar.hotelbooking.exception.BookingException;
import com.sagar.hotelbooking.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AuthService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public void register(RegisterRequest req) {
        if (users.existsByUsername(req.username())) {
            throw new BookingException("Username already taken");
        }
        // Self-registered users are always plain USERs. Only the seeded admin is ADMIN.
        users.save(new AppUser(req.username(), encoder.encode(req.password()), Role.USER));
    }
}