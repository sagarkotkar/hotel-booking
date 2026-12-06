package com.sagar.hotelbooking.controller;

import com.sagar.hotelbooking.dto.BookingRequest;
import com.sagar.hotelbooking.dto.BookingResponse;
import com.sagar.hotelbooking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Booking endpoints.
 *
 * <p>The caller's identity always comes from the authenticated principal, never from the
 * request body, so a user cannot book or list bookings on someone else's behalf.
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><th>Method</th><th>Path</th><th>Access</th></tr>
 *   <tr><td>POST</td><td>/api/bookings</td><td>USER, ADMIN</td></tr>
 *   <tr><td>GET</td><td>/api/bookings/me</td><td>USER, ADMIN</td></tr>
 *   <tr><td>POST</td><td>/api/bookings/{id}/cancel</td><td>owner of the booking, or ADMIN</td></tr>
 *   <tr><td>GET</td><td>/api/admin/bookings</td><td>ADMIN</td></tr>
 * </table>
 */
@RestController
public class BookingController {

    private final BookingService bookings;

    /** @param bookings service holding the booking business rules */
    public BookingController(BookingService bookings) { this.bookings = bookings; }

    /**
     * Books a room for the logged-in user.
     *
     * @param req  room id and stay dates (validated)
     * @param auth current principal; its name becomes the booking's owner
     * @return the created booking, with {@code 201 Created};
     *         {@code 409 Conflict} if the dates overlap an existing booking
     */
    @PostMapping("/api/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest req, Authentication auth) {
        return bookings.book(req, auth.getName());
    }

    /**
     * Lists the logged-in user's own bookings (both confirmed and cancelled).
     *
     * @param auth current principal
     * @return the caller's bookings
     */
    @GetMapping("/api/bookings/me")
    public List<BookingResponse> mine(Authentication auth) {
        return bookings.myBookings(auth.getName());
    }

    /**
     * Cancels a booking. Regular users may cancel only their own; admins may cancel any.
     *
     * @param id   id of the booking to cancel
     * @param auth current principal
     * @return the booking with status {@code CANCELLED};
     *         {@code 403} if not the owner, {@code 404} if missing, {@code 409} if already cancelled
     */
    @PostMapping("/api/bookings/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, Authentication auth) {
        // Ownership is checked in the service; here we only work out whether the caller is an admin.
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return bookings.cancel(id, auth.getName(), isAdmin);
    }

    /**
     * Lists every booking in the system. Admin only — enforced both by the URL rule in
     * {@code SecurityConfig} and by {@code @PreAuthorize} here (defence in depth).
     *
     * @return all bookings
     */
    @GetMapping("/api/admin/bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingResponse> all() { return bookings.all(); }
}
