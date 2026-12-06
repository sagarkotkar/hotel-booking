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

/**
 * Booking business logic: creating, listing and cancelling bookings.
 *
 * <p>Every public method runs in a transaction, so entities are converted to DTOs while their
 * lazy relations can still be loaded, and any exception rolls the whole operation back.
 */
@Service
public class BookingService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final AppUserRepository users;

    /**
     * @param bookings booking repository
     * @param rooms    room repository (used for the pessimistic lock)
     * @param users    user repository (to resolve the booking owner)
     */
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
     *
     * <p>Steps: validate dates, lock the room row, check for overlap, insert, commit (unlock).
     *
     * @param req      validated booking request
     * @param username the authenticated user making the booking
     * @return the new booking
     * @throws BookingException  if the dates are invalid or overlap an existing booking (409)
     * @throws NotFoundException if the room or user does not exist (404)
     * @throws org.springframework.dao.PessimisticLockingFailureException
     *         if the room stays locked by another booking for more than 5 s (409)
     */
    @Transactional
    public BookingResponse book(BookingRequest req, String username) {
        // Cross-field check that Bean Validation on the record can't express.
        if (!req.checkOut().isAfter(req.checkIn())) {
            throw new BookingException("checkOut must be after checkIn");
        }
        Room room = rooms.findByIdForUpdate(req.roomId())           // <-- row lock taken here
                .orElseThrow(() -> new NotFoundException("Room not found: " + req.roomId()));

        // Safe now: no other transaction can book this room until we commit.
        if (bookings.existsOverlap(room.getId(), req.checkIn(), req.checkOut())) {
            throw new BookingException("Room " + room.getRoomNumber() + " is already booked for these dates");
        }
        AppUser user = users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return BookingResponse.from(bookings.save(new Booking(room, user, req.checkIn(), req.checkOut())));
    }                                                                 // <-- lock released on commit

    /**
     * @param username owner's login name
     * @return that user's bookings, any status
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> myBookings(String username) {
        return bookings.findByUserUsername(username).stream().map(BookingResponse::from).toList();
    }

    /**
     * Admin view of every booking. Access is restricted by the controller/security layer.
     *
     * @return all bookings
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> all() {
        return bookings.findAll().stream().map(BookingResponse::from).toList();
    }

    /**
     * Booking has @Version, so two simultaneous cancels/edits can't silently overwrite each other.
     *
     * <p>No explicit {@code save()} is needed: the entity is managed, so JPA dirty checking
     * writes the status change (and bumps the version) on commit.
     *
     * @param bookingId booking to cancel
     * @param username  the caller
     * @param isAdmin   whether the caller is an admin (admins may cancel anyone's booking)
     * @return the cancelled booking
     * @throws NotFoundException     if the booking does not exist (404)
     * @throws AccessDeniedException if a non-admin tries to cancel someone else's booking (403)
     * @throws BookingException      if the booking is already cancelled (409)
     */
    @Transactional
    public BookingResponse cancel(Long bookingId, String username, boolean isAdmin) {
        Booking b = bookings.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        // Ownership check: users may only touch their own bookings.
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
