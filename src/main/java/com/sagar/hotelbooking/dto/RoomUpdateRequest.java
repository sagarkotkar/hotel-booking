package com.sagar.hotelbooking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Request body for {@code PUT /api/rooms/{id}} (admin only).
 *
 * <p>The client must send back the version it last read (optimistic locking). If the room was
 * changed by someone else since then, the server rejects the update with {@code 409 Conflict}
 * instead of silently overwriting the other change ("lost update").
 *
 * <p>The room number is intentionally not editable.
 *
 * @param type          new room type
 * @param pricePerNight new nightly rate; must be greater than zero
 * @param version       the {@code version} from the client's last {@link RoomResponse}
 */
public record RoomUpdateRequest(
        @NotBlank String type,
        @NotNull @Positive BigDecimal pricePerNight,
        @NotNull Long version) { }
