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

@RestController
public class BookingController {

    private final BookingService bookings;

    public BookingController(BookingService bookings) { this.bookings = bookings; }

    @PostMapping("/api/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest req, Authentication auth) {
        return bookings.book(req, auth.getName());
    }

    @GetMapping("/api/bookings/me")
    public List<BookingResponse> mine(Authentication auth) {
        return bookings.myBookings(auth.getName());
    }

    @PostMapping("/api/bookings/{id}/cancel")
    public BookingResponse cancel(@PathVariable Long id, Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return bookings.cancel(id, auth.getName(), isAdmin);
    }

    @GetMapping("/api/admin/bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingResponse> all() { return bookings.all(); }
}
