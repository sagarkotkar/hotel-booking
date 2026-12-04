package com.sagar.hotelbooking.dto;

import com.sagar.hotelbooking.entity.Booking;
import com.sagar.hotelbooking.entity.BookingStatus;

import java.time.LocalDate;

public record BookingResponse(Long id, Long roomId, String roomNumber, String username,
                              LocalDate checkIn, LocalDate checkOut, BookingStatus status) {
    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getRoom().getId(), b.getRoom().getRoomNumber(),
                b.getUser().getUsername(), b.getCheckIn(), b.getCheckOut(), b.getStatus());
    }
}
