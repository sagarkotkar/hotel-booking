package com.sagar.hotelbooking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String roomNumber;

    @Column(nullable = false)
    private String type; // e.g. SINGLE, DOUBLE, SUITE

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

    protected Room() { }

    public Room(String roomNumber, String type, BigDecimal pricePerNight) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
    }

    public Long getId() { return id; }
    public String getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public Long getVersion() { return version; }

    public void setType(String type) { this.type = type; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }
}
