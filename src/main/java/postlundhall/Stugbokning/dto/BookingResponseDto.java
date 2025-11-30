package postlundhall.Stugbokning.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponseDto(
        Long id,
        String guestName,
        String email,
        String cabinName,
        LocalDate fromDate,
        LocalDate toDate,
        int numberOfGuests,
        String guestComment,
        BigDecimal totalPrice,
        LocalDate bookedAt
) {}