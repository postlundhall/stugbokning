package postlundhall.stugbokning2.dto;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record BookingRequestDto (
        @NotBlank String guestName,
        @Email @NotBlank String email,
        @NotNull Long cabinId,
        @NotNull @FutureOrPresent LocalDate startDate,
        @NotNull @Future LocalDate endDate,
        String guestComment,
        @Min(1) @Max(20) int numberOfGuests
){
    // Validate that endDate is after startDate
    public boolean isValidDateRange() {
        return endDate != null && startDate != null && !endDate.isBefore(startDate.plusDays(1));
    }
}
