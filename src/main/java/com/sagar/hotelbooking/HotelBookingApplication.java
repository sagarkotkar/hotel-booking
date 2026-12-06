package com.sagar.hotelbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Hotel Booking application.
 *
 * <p>{@link SpringBootApplication @SpringBootApplication} turns on component scanning for this
 * package and all sub-packages ({@code config}, {@code controller}, {@code service}, ...), and
 * enables Spring Boot auto-configuration (embedded Tomcat, JPA/Hibernate, H2, Spring Security,
 * springdoc OpenAPI).
 *
 * <p>Once started, the app serves:
 * <ul>
 *   <li>the single-page frontend at {@code http://localhost:8080/}</li>
 *   <li>the REST API under {@code /api/**}</li>
 *   <li>Swagger UI at {@code /swagger-ui.html}</li>
 *   <li>the H2 database console at {@code /h2-console}</li>
 * </ul>
 */
@SpringBootApplication
public class HotelBookingApplication {

    /**
     * Boots the Spring application context and starts the embedded web server.
     *
     * @param args command-line arguments; Spring properties can be overridden here,
     *             e.g. {@code --app.admin.password=secret}
     */
    public static void main(String[] args) {
        SpringApplication.run(HotelBookingApplication.class, args);
    }

}
