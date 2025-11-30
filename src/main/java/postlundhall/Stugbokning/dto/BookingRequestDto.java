package postlundhall.Stugbokning.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record BookingRequestDto(
        @NotBlank String guestName,
        @Email @NotBlank String email,
        @NotNull Long cabinId,
        @NotNull @FutureOrPresent LocalDate fromDate,
        @NotNull @Future LocalDate toDate,
        String guestComment,
        @Min(1) @Max(20) int numberOfGuests
) {
    // Validate that toDate is after fromDate
    public boolean isValidDateRange() {
        return toDate != null && fromDate != null && !toDate.isBefore(fromDate.plusDays(1));
    }
}