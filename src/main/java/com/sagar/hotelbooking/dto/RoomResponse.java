package com.sagar.hotelbooking.dto;

import com.sagar.hotelbooking.entity.Room;
import java.math.BigDecimal;

public record RoomResponse(Long id, String roomNumber, String type, BigDecimal pricePerNight, Long version) {
    public static RoomResponse from(Room r) {
        return new RoomResponse(r.getId(), r.getRoomNumber(), r.getType(), r.getPricePerNight(), r.getVersion());
    }
}
