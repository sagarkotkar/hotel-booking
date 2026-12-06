package com.sagar.hotelbooking.config;

import com.sagar.hotelbooking.entity.AppUser;
import com.sagar.hotelbooking.entity.Role;
import com.sagar.hotelbooking.entity.Room;
import com.sagar.hotelbooking.repository.AppUserRepository;
import com.sagar.hotelbooking.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/**
 * Seeds the database with starter data the first time the app starts.
 *
 * <p>As a {@link CommandLineRunner}, {@link #run(String...)} is called once, after the Spring
 * context is fully initialised. Each step is idempotent, so restarting the app against the
 * same H2 file database does not create duplicates:
 * <ul>
 *   <li>creates the {@code admin} user (role {@link Role#ADMIN}) if it does not exist yet;</li>
 *   <li>creates three sample rooms if the {@code rooms} table is empty.</li>
 * </ul>
 *
 * <p>The admin is the <em>only</em> way to get an ADMIN account — self-registration always
 * produces {@link Role#USER} (see {@code AuthService}).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository users;
    private final RoomRepository rooms;
    private final PasswordEncoder encoder;
    private final String adminPassword;

    /**
     * @param users         repository used to check for / create the admin user
     * @param rooms         repository used to check for / create the sample rooms
     * @param encoder       BCrypt encoder so the admin password is never stored in plain text
     * @param adminPassword admin password taken from the {@code app.admin.password} property;
     *                      falls back to {@code admin123} when the property is not set
     */
    public DataSeeder(AppUserRepository users, RoomRepository rooms, PasswordEncoder encoder,
                      @Value("${app.admin.password:admin123}") String adminPassword) {
        this.users = users;
        this.rooms = rooms;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
    }

    /**
     * Inserts the default admin and sample rooms if they are missing.
     *
     * @param args command-line arguments (unused)
     */
    @Override
    public void run(String... args) {
        // Only create the admin once; the password is hashed before it is saved.
        if (!users.existsByUsername("admin")) {
            users.save(new AppUser("admin", encoder.encode(adminPassword), Role.ADMIN));
        }
        // Only seed rooms into an empty table, so admin-created rooms are never touched.
        if (rooms.count() == 0) {
            rooms.save(new Room("101", "SINGLE", new BigDecimal("2500")));
            rooms.save(new Room("102", "DOUBLE", new BigDecimal("4000")));
            rooms.save(new Room("201", "SUITE", new BigDecimal("9000")));
        }
    }
}
