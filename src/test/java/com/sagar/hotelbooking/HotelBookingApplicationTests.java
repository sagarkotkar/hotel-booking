package com.sagar.hotelbooking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: starts the full Spring context (all beans, JPA, security, the data seeder)
 * and fails if anything is misconfigured.
 */
@SpringBootTest
class HotelBookingApplicationTests {

    /** Passes as long as the application context starts without errors. */
    @Test
    void contextLoads() {
    }

}
