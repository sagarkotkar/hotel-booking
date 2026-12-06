/**
 * JPA entities and enums — the persistent domain model.
 *
 * <p>Tables ({@code app_users}, {@code rooms}, {@code bookings}) are created and updated
 * automatically by Hibernate ({@code ddl-auto: update}). A {@code Booking} links one
 * {@code Room} to one {@code AppUser} for a date range.
 */
package com.sagar.hotelbooking.entity;
