package com.sagar.hotelbooking.dto;

import com.sagar.hotelbooking.entity.Booking;
import com.sagar.hotelbooking.entity.BookingStatus;

import java.time.LocalDate;

/**
 * Booking as returned by the API.
 *
 * <p>A flat, read-only view of a {@link Booking} entity. Returning DTOs instead of entities
 * keeps lazy JPA relations and password hashes out of the JSON.
 *
 * @param id         booking id
 * @param roomId     id of the booked room
 * @param roomNumber human-readable room number, e.g. {@code "101"}
 * @param username   owner of the booking
 * @param checkIn    first night
 * @param checkOut   departure day
 * @param status     {@code CONFIRMED} or {@code CANCELLED}
 */
public record BookingResponse(Long id, Long roomId, String roomNumber, String username,
                              LocalDate checkIn, LocalDate checkOut, BookingStatus status) {

    /**
     * Maps an entity to its API representation.
     *
     * <p>Must be called inside a transaction: {@code room} and {@code user} are lazy-loaded,
     * and {@code open-in-view} is disabled, so touching them after the transaction ends would
     * throw a {@code LazyInitializationException}.
     *
     * @param b the booking entity
     * @return the DTO
     */
    public static BookingResponse from(Booking b) {
        return new BookingResponse(b.getId(), b.getRoom().getId(), b.getRoom().getRoomNumber(),
                b.getUser().getUsername(), b.getCheckIn(), b.getCheckOut(), b.getStatus());
    }
}
