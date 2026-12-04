package com.sagar.hotelbooking.repository;
import com.sagar.hotelbooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Two stays overlap when: existing.checkIn < new.checkOut AND existing.checkOut > new.checkIn
    @Query("""
           select count(b) > 0 from Booking b
           where b.room.id = :roomId
             and b.status = com.sagar.hotelbooking.entity.BookingStatus.CONFIRMED
             and b.checkIn < :checkOut
             and b.checkOut > :checkIn
           """)
    boolean existsOverlap(@Param("roomId") Long roomId,
                          @Param("checkIn") LocalDate checkIn,
                          @Param("checkOut") LocalDate checkOut);

    List<Booking> findByUserUsername(String username);
}
