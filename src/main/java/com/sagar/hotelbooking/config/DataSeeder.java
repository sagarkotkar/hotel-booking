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

/** Creates a default admin and a few rooms the first time the app starts. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository users;
    private final RoomRepository rooms;
    private final PasswordEncoder encoder;
    private final String adminPassword;

    public DataSeeder(AppUserRepository users, RoomRepository rooms, PasswordEncoder encoder,
                      @Value("${app.admin.password:admin123}") String adminPassword) {
        this.users = users;
        this.rooms = rooms;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByUsername("admin")) {
            users.save(new AppUser("admin", encoder.encode(adminPassword), Role.ADMIN));
        }
        if (rooms.count() == 0) {
            rooms.save(new Room("101", "SINGLE", new BigDecimal("2500")));
            rooms.save(new Room("102", "DOUBLE", new BigDecimal("4000")));
            rooms.save(new Room("201", "SUITE", new BigDecimal("9000")));
        }
    }
}
