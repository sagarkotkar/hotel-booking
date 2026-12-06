package com.sagar.hotelbooking.controller;

import com.sagar.hotelbooking.dto.RegisterRequest;
import com.sagar.hotelbooking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * Account endpoints under {@code /api/auth}.
 *
 * <p>There is no "login" endpoint: the API uses stateless HTTP Basic auth, so the client sends
 * {@code Authorization: Basic ...} on every request. {@code GET /api/auth/me} is the usual way
 * to check that a username/password pair is valid.
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><th>Method</th><th>Path</th><th>Access</th></tr>
 *   <tr><td>POST</td><td>/api/auth/register</td><td>public</td></tr>
 *   <tr><td>GET</td><td>/api/auth/me</td><td>any authenticated user</td></tr>
 * </table>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    /** @param auth service that performs the actual registration */
    public AuthController(AuthService auth) { this.auth = auth; }

    /**
     * Registers a new account with role {@code USER}.
     *
     * @param req username and password; validated by Bean Validation ({@code @Valid}),
     *            invalid input yields {@code 400 Bad Request}
     * @return a confirmation message; responds with {@code 201 Created}
     *         ({@code 409 Conflict} if the username is already taken)
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest req) {
        auth.register(req);
        return Map.of("message", "Registered " + req.username());
    }

    /**
     * Returns who the caller is logged in as and which roles they have.
     * Handy for checking credentials; the frontend uses it to decide whether to show admin views.
     *
     * @param authentication the current principal, injected by Spring Security
     * @return {@code {"username": "...", "roles": ["ROLE_USER" | "ROLE_ADMIN"]}}
     */
    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        return Map.of("username", authentication.getName(),
                      "roles", authentication.getAuthorities().stream()
                              .map(a -> a.getAuthority())
                              // Keep only roles; drop any other kinds of authorities.
                              .filter(a -> a.startsWith("ROLE_"))
                              .toList());
    }
}
