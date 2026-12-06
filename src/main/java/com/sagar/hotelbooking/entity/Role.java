package com.sagar.hotelbooking.entity;

/**
 * Authorization role of an {@link AppUser}.
 *
 * <p>Spring Security exposes each role as an authority with a {@code ROLE_} prefix
 * ({@code ROLE_USER}, {@code ROLE_ADMIN}), which is what {@code hasRole('ADMIN')} checks.
 */
public enum Role {
    /** Regular guest: can browse rooms and manage their own bookings. Given to every self-registered account. */
    USER,
    /** Hotel staff: can also create/update rooms and see or cancel all bookings. Only the seeded {@code admin} account has it. */
    ADMIN
}
