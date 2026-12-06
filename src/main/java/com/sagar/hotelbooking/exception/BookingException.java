package com.sagar.hotelbooking.exception;

/**
 * A business-rule violation, e.g. overlapping dates, an already-cancelled booking,
 * or a username that is already taken.
 *
 * <p>Unchecked, so it also rolls back the current {@code @Transactional} method.
 * {@link GlobalExceptionHandler} turns it into {@code 409 Conflict} with the message as detail.
 */
public class BookingException extends RuntimeException {
    /** @param message user-facing explanation, returned in the response's {@code detail} */
    public BookingException(String message) { super(message); }
}
