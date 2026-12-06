package com.sagar.hotelbooking.entity;

/** Lifecycle state of a {@link Booking}. */
public enum BookingStatus {
    /** Active booking; blocks the room for its dates. */
    CONFIRMED,
    /** Cancelled by the guest or an admin; no longer blocks the room. */
    CANCELLED

}
