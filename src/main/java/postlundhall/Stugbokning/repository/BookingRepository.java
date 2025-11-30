package postlundhall.Stugbokning.repository;

import postlundhall.Stugbokning.model.Booking;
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
          AND b.fromDate < :toDate
          AND b.toDate > :fromDate
        """)
    boolean existsOverlappingBooking(
            @Param("cabinId") Long cabinId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    // Query db for the latest end date of any booking that precedes a specified date
    @Query("""
    SELECT MAX(b.toDate)
    FROM Booking b
    WHERE b.cabin.id = :cabinId
      AND b.fromDate < :searchUntil
      AND b.toDate >= :startFrom
    """)
    LocalDate findLatestEndDateBefore(
            @Param("cabinId") Long cabinId,
            @Param("startFrom") LocalDate startFrom,
            @Param("searchUntil") LocalDate searchUntil
    );
}