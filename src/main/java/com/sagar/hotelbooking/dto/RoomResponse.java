package com.sagar.hotelbooking.dto;

import com.sagar.hotelbooking.entity.Room;
import java.math.BigDecimal;

/**
 * Room as returned by the API.
 *
 * @param id            room id
 * @param roomNumber    room number, e.g. {@code "101"}
 * @param type          room type, e.g. {@code SUITE}
 * @param pricePerNight nightly rate
 * @param version       optimistic-locking version; clients must echo it back in
 *                      {@link RoomUpdateRequest} when updating the room
 */
public record RoomResponse(Long id, String roomNumber, String type, BigDecimal pricePerNight, Long version) {

    /**
     * Maps an entity to its API representation.
     *
     * @param r the room entity
     * @return the DTO
     */
    public static RoomResponse from(Room r) {
        return new RoomResponse(r.getId(), r.getRoomNumber(), r.getType(), r.getPricePerNight(), r.getVersion());
    }
}
