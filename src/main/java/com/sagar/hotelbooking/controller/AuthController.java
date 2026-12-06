package com.sagar.hotelbooking.controller;

import com.sagar.hotelbooking.dto.RegisterRequest;
import com.sagar.hotelbooking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest req) {
        auth.register(req);
        return Map.of("message", "Registered " + req.username());
    }

    /** Handy for checking who you are logged in as and what roles you have. */
    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        return Map.of("username", authentication.getName(),
                      "roles", authentication.getAuthorities().stream()
                              .map(a -> a.getAuthority())
                              .filter(a -> a.startsWith("ROLE_"))
                              .toList());
    }
}
