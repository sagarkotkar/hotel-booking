package com.sagar.hotelbooking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RoomRequest(
        @NotBlank String roomNumber,
        @NotBlank String type,
        @NotNull @Positive BigDecimal pricePerNight) { }
