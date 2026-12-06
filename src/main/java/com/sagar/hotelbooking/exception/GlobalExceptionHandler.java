package com.sagar.hotelbooking.exception;

import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Converts exceptions thrown by any controller into consistent JSON error responses.
 *
 * <p>Every handler returns a {@link ProblemDetail} (RFC 9457, {@code application/problem+json}),
 * e.g.:
 * <pre>{@code
 * { "type": "about:blank", "title": "Conflict", "status": 409,
 *   "detail": "Room 101 is already booked for these dates", "instance": "/api/bookings" }
 * }</pre>
 * The frontend shows the {@code detail} field to the user.
 *
 * <table>
 *   <caption>Exception to HTTP status mapping</caption>
 *   <tr><th>Exception</th><th>Status</th></tr>
 *   <tr><td>{@link ObjectOptimisticLockingFailureException}</td><td>409</td></tr>
 *   <tr><td>{@link PessimisticLockingFailureException}</td><td>409</td></tr>
 *   <tr><td>{@link BookingException}</td><td>409</td></tr>
 *   <tr><td>{@link NotFoundException}</td><td>404</td></tr>
 *   <tr><td>{@link MethodArgumentNotValidException}</td><td>400</td></tr>
 * </table>
 * Authentication/authorization failures (401/403) are handled by Spring Security itself.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Someone else modified the same row between our read and our write (version mismatch).
     *
     * @param ex the locking failure
     * @return {@code 409 Conflict} asking the client to reload and retry
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail optimistic(ObjectOptimisticLockingFailureException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "This record was changed by someone else. Reload it and try again.");
    }

    /**
     * Could not acquire the room's row lock within the 5 s timeout, because another booking
     * transaction for the same room is still running.
     *
     * @param ex the lock-timeout failure
     * @return {@code 409 Conflict} asking the client to retry
     */
    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ProblemDetail pessimistic(PessimisticLockingFailureException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "The room is busy being booked by someone else. Please retry.");
    }

    /**
     * A business rule was broken; the exception message is safe to show to the user.
     *
     * @param ex the rule violation
     * @return {@code 409 Conflict} with the exception message as detail
     */
    @ExceptionHandler(BookingException.class)
    public ProblemDetail booking(BookingException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * A referenced room, booking or user does not exist.
     *
     * @param ex the lookup failure
     * @return {@code 404 Not Found} with the exception message as detail
     */
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * A {@code @Valid} request body failed Bean Validation.
     *
     * @param ex the validation failure, holding one error per invalid field
     * @return {@code 400 Bad Request} whose detail lists every failure,
     *         e.g. {@code [password: size must be between 6 and 2147483647]}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalid(MethodArgumentNotValidException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                ex.getBindingResult().getFieldErrors().stream()
                        .map(e -> e.getField() + ": " + e.getDefaultMessage())
                        .toList().toString());
    }
}
