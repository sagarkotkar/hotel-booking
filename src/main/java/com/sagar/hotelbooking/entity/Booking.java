package com.sagar.hotelbooking.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * A reservation of one {@link Room} by one {@link AppUser} for a date range,
 * stored in the {@code bookings} table.
 *
 * <p>Bookings are never deleted; cancelling just flips {@link #getStatus() status} to
 * {@link BookingStatus#CANCELLED}, which keeps history and frees the dates for others
 * (the overlap check only considers {@code CONFIRMED} bookings).
 */
@Entity
@Table(name = "bookings")
public class Booking {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The booked room. Lazy: only loaded from the DB when actually accessed. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Room room;

    /** The guest who owns the booking. Lazy, like {@link #room}. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AppUser user;

    /** First night of the stay (inclusive). */
    @Column(nullable = false)
    private LocalDate checkIn;

    /** Departure day (exclusive — the room is free again that night). */
    @Column(nullable = false)
    private LocalDate checkOut;

    /** New bookings start out confirmed. Stored by name, not ordinal. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.CONFIRMED;

    @Version
    private Long version; // optimistic locking for cancel/update

    /** Required by JPA; not for application use. */
    protected Booking() { }

    /**
     * Creates a new, {@link BookingStatus#CONFIRMED confirmed} booking.
     * Date validity and overlap checks are the caller's job ({@code BookingService}).
     *
     * @param room     the room being booked
     * @param user     the guest
     * @param checkIn  first night (inclusive)
     * @param checkOut departure day (exclusive)
     */
    public Booking(Room room, AppUser user, LocalDate checkIn, LocalDate checkOut) {
        this.room = room;
        this.user = user;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    /** @return the primary key */
    public Long getId() { return id; }
    /** @return the booked room (lazy proxy until accessed) */
    public Room getRoom() { return room; }
    /** @return the guest (lazy proxy until accessed) */
    public AppUser getUser() { return user; }
    /** @return first night of the stay */
    public LocalDate getCheckIn() { return checkIn; }
    /** @return departure day */
    public LocalDate getCheckOut() { return checkOut; }
    /** @return current status */
    public BookingStatus getStatus() { return status; }
    /** @return optimistic-locking version, managed by Hibernate */
    public Long getVersion() { return version; }

    /**
     * Marks the booking as cancelled. The change is written to the DB when the surrounding
     * transaction commits (JPA dirty checking), together with a version increment.
     */
    public void cancel() { this.status = BookingStatus.CANCELLED; }

}
