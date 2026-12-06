package com.sagar.hotelbooking.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Request body for {@code POST /api/bookings}.
 *
 * <p>Bean Validation checks each field on its own; the cross-field rule
 * "checkOut must be after checkIn" is enforced in {@code BookingService#book}.
 * The booked stay is the half-open range {@code [checkIn, checkOut)} — the guest leaves on
 * the check-out day, so another guest may check in that same day.
 *
 * @param roomId   id of the room to book
 * @param checkIn  first night of the stay; today or later
 * @param checkOut departure day; strictly in the future
 */
public record BookingRequest(
        @NotNull Long roomId,
        @NotNull @FutureOrPresent LocalDate checkIn,
        @NotNull @Future LocalDate checkOut) { }
