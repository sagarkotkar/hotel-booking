package com.sagar.hotelbooking.exception;

/**
 * Thrown when a requested room, booking or user does not exist.
 * {@link GlobalExceptionHandler} turns it into {@code 404 Not Found}.
 */
public class NotFoundException extends RuntimeException {
    /** @param message user-facing explanation, e.g. {@code "Room not found: 42"} */
    public NotFoundException(String message) { super(message); }
}
