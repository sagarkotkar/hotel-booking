package com.sagar.hotelbooking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Request body for creating a room ({@code POST /api/rooms}, admin only).
 *
 * @param roomNumber unique room number, e.g. {@code "305"}
 * @param type       free-text room type, e.g. {@code SINGLE}, {@code DOUBLE}, {@code SUITE}
 * @param pricePerNight nightly rate; must be greater than zero. {@link BigDecimal} avoids
 *                      floating-point rounding errors with money
 */
public record RoomRequest(
        @NotBlank String roomNumber,
        @NotBlank String type,
        @NotNull @Positive BigDecimal pricePerNight) { }
