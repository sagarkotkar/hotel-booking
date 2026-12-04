package com.sagar.hotelbooking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** The client must send back the version it last read (optimistic locking). */
public record RoomUpdateRequest(
        @NotBlank String type,
        @NotNull @Positive BigDecimal pricePerNight,
        @NotNull Long version) { }
