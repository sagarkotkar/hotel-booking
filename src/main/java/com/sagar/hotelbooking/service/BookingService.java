package com.sagar.hotelbooking.service;

import com.sagar.hotelbooking.dto.BookingRequest;
import com.sagar.hotelbooking.dto.BookingResponse;
import com.sagar.hotelbooking.entity.AppUser;
import com.sagar.hotelbooking.entity.Booking;
import com.sagar.hotelbooking.entity.BookingStatus;
import com.sagar.hotelbooking.entity.Room;
import com.sagar.hotelbooking.exception.BookingException;
import com.sagar.hotelbooking.exception.NotFoundException;
import com.sagar.hotelbooking.repository.AppUserRepository;
import com.sagar.hotelbooking.repository.BookingRepository;
import com.sagar.hotelbooking.repository.RoomRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final AppUserRepository users;

    public BookingService(BookingRepository bookings, RoomRepository rooms, AppUserRepository users) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.users = users;
    }

    /**
     * PESSIMISTIC LOCKING in action.
     * Without the lock, two users could both run "existsOverlap" at the same time,
     * both see "free", and both insert -> DOUBLE BOOKING.
     * With SELECT ... FOR UPDATE on the room, the second user waits until the
     * first transaction commits, then sees the first booking and is rejected.
     */
    @Transactional
    public BookingResponse book(BookingRequest req, String username) {
        if (!req.checkOut().isAfter(req.checkIn())) {
            throw new BookingException("checkOut must be after checkIn");
        }
        Room room = rooms.findByIdForUpdate(req.roomId())           // <-- row lock taken here
                .orElseThrow(() -> new NotFoundException("Room not found: " + req.roomId()));

        if (bookings.existsOverlap(room.getId(), req.checkIn(), req.checkOut())) {
            throw new BookingException("Room " + room.getRoomNumber() + " is already booked for these dates");
        }
        AppUser user = users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return BookingResponse.from(bookings.save(new Booking(room, user, req.checkIn(), req.checkOut())));
    }                                                                 // <-- lock released on commit

    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String username) {
        return bookings.findByUserUsername(username).stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> all() {
        return bookings.findAll().stream().map(BookingResponse::from).toList();
    }

    /** Booking has @Version, so two simultaneous cancels/edits can't silently overwrite each other. */
    @Transactional
    public BookingResponse cancel(Long bookingId, String username, boolean isAdmin) {
        Booking b = bookings.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        if (!isAdmin && !b.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You can only cancel your own bookings");
        }
        if (b.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingException("Booking already cancelled");
        }
        b.cancel();
        return BookingResponse.from(b);
    }
}
