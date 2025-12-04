package postlundhall.stugbokning2.Repository;

import postlundhall.stugbokning2.Model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Query db for any conflicting booking
    @Query("""
        SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
        FROM Booking b
        WHERE b.cabin.id = :cabinId
          AND b.startDate < :endDate
          AND b.endDate > :startDate
        """)
    boolean existsOverlappingBooking(
            @Param("cabinId") Long cabinId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
            );

    // Query db for the latest end date of any booking that precedes the specified date
    @Query("""
    SELECT MAX(b.endDate)
    FROM Booking b
    WHERE b.cabin.id = :cabinId
      AND b.startDate < :searchUntil
      AND b.endDate >= :startFrom
    """)
    LocalDate findLatestEndDateBefore(
            @Param("cabinId") Long cabinId,
            @Param("startFrom") LocalDate startFrom,
            @Param("searchUntil") LocalDate searchUntil
            );
}