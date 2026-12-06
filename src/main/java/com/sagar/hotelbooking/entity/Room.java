package com.sagar.hotelbooking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * A bookable hotel room, stored in the {@code rooms} table.
 *
 * <p>This entity demonstrates both concurrency strategies used in the app:
 * <ul>
 *   <li><b>Optimistic locking</b> via {@link #version} — protects admin edits
 *       (see {@code RoomService#update}).</li>
 *   <li><b>Pessimistic locking</b> — the room row is locked with {@code SELECT ... FOR UPDATE}
 *       while a booking is being made, so the same room can't be double-booked
 *       (see {@code RoomRepository#findByIdForUpdate} and {@code BookingService#book}).</li>
 * </ul>
 */
@Entity
@Table(name = "rooms")
public class Room {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable room number shown to guests; unique and not editable after creation. */
    @Column(nullable = false, unique = true)
    private String roomNumber;

    @Column(nullable = false)
    private String type; // e.g. SINGLE, DOUBLE, SUITE

    /** Nightly rate. {@link BigDecimal} keeps money exact (no floating-point rounding). */
    @Column(nullable = false)
    private BigDecimal pricePerNight;

    /**
     * OPTIMISTIC LOCKING.
     * Hibernate adds "WHERE version = ?" to every UPDATE and increments it.
     * If someone else changed the row first, 0 rows are updated and
     * an ObjectOptimisticLockingFailureException is thrown.
     */
    @Version
    private Long version;

    /** Required by JPA; not for application use. */
    protected Room() { }

    /**
     * @param roomNumber    unique room number
     * @param type          room type, e.g. {@code SINGLE}
     * @param pricePerNight nightly rate
     */
    public Room(String roomNumber, String type, BigDecimal pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
    }

    /** @return the primary key */
    public Long getId() { return id; }
    /** @return the room number */
    public String getRoomNumber() { return roomNumber; }
    /** @return the room type */
    public String getType() { return type; }
    /** @return the nightly rate */
    public BigDecimal getPricePerNight() { return pricePerNight; }
    /** @return optimistic-locking version, managed by Hibernate */
    public Long getVersion() { return version; }

    /** @param type new room type */
    public void setType(String type) { this.type = type; }
    /** @param pricePerNight new nightly rate */
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
}
