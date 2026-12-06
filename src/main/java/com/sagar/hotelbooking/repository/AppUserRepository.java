package com.sagar.hotelbooking.repository;

import com.sagar.hotelbooking.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Data access for {@link AppUser}.
 *
 * <p>Spring Data JPA generates the implementation at startup; the queries are derived from the
 * method names (e.g. {@code findByUsername} becomes {@code ... where username = ?}).
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /**
     * @param username login name
     * @return the user, or empty if no such username exists
     */
    Optional<AppUser> findByUsername(String username);

    /**
     * Cheaper than {@link #findByUsername} when only existence matters.
     *
     * @param username login name
     * @return {@code true} if a user with that name exists
     */
    boolean existsByUsername(String username);
}
