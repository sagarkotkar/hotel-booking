/**
 * Hotel Booking — a Spring Boot REST API (plus a small static web UI) for browsing hotel rooms,
 * registering, and booking rooms without double-booking.
 *
 * <h2>Layers</h2>
 * <pre>
 *  HTTP request
 *     |
 *  security    -- HTTP Basic auth, URL + method-level role checks
 *     |
 *  controller  -- maps URLs to methods, validates request DTOs
 *     |
 *  service     -- business rules, transactions, locking
 *     |
 *  repository  -- Spring Data JPA interfaces
 *     |
 *  entity      -- JPA-mapped tables in an H2 file database (./data/hoteldb)
 * </pre>
 * Cross-cutting packages: {@code dto} (API request/response records), {@code exception}
 * (errors mapped to RFC 9457 problem responses) and {@code config} (seed data, OpenAPI).
 *
 * <h2>Concurrency</h2>
 * <ul>
 *   <li><b>Pessimistic locking</b> prevents two users from booking the same room for
 *       overlapping dates at the same time.</li>
 *   <li><b>Optimistic locking</b> ({@code @Version}) prevents lost updates when two admins
 *       edit the same room.</li>
 * </ul>
 */
package com.sagar.hotelbooking;
