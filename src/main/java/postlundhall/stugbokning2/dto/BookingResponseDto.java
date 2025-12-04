package postlundhall.stugbokning2.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Data transfer object (record) for API
public record BookingResponseDto (
    Long id,
    String guestName,
    String email,
    String cabinName,
    LocalDate startDate,
    LocalDate endDate,
    int numberOfGuests,
    String guestComment,
    BigDecimal totalPrice,
    LocalDate bookedAt
    )
{
}
