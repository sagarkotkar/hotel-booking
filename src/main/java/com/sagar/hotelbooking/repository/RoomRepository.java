package com.sagar.hotelbooking.repository;

import com.sagar.hotelbooking.entity.Room;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * PESSIMISTIC LOCKING.
     * Generates: SELECT ... FROM rooms WHERE id = ? FOR UPDATE
     * The DB row stays locked until the surrounding @Transactional method ends,
     * so a second transaction trying to lock the same room WAITS.
     * The timeout (ms) stops it from waiting forever.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("select r from Room r where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
}
