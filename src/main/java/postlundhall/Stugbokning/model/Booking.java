package postlundhall.Stugbokning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String guestName;
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cabin_id", nullable = false)
    private Cabin cabin;

    private LocalDate fromDate;
    private LocalDate toDate;

    private BigDecimal totalPrice;

    @Min(value = 1, message = "Ange minst en gäst")
    @Max(value = 20, message = "Våra stugor rymmer som flest 20 gäster")
    private int numberOfGuests = 1;

    @Size(max = 255, message = "Meddelandet får vara som högst 255 tecken långt")
    private String guestComment;

    private LocalDate bookedAt;

    // Set bookedAt date and calculate total price after the entity has been populated with all its other values
    @PrePersist
    @PreUpdate
    private void SetBookedAtAndCalculateTotalPrice() {
        // Set bookedAt date automatically on persist
        if (bookedAt == null) {
            bookedAt = LocalDate.now();
        }

        // Calculate total price
        if (cabin != null && fromDate != null && toDate != null && fromDate.isBefore(toDate)) {
            long days = ChronoUnit.DAYS.between(fromDate, toDate);
            totalPrice = cabin.getDailyPrice().multiply(BigDecimal.valueOf(days));
        } else {
            totalPrice = BigDecimal.ZERO;
        }
    }
}
