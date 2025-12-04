package postlundhall.stugbokning2.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private Long id;

    private String guestName;
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Cabin cabin;

    private LocalDate startDate;
    private LocalDate endDate;

    private BigDecimal totalPrice;

    @Min(value = 1, message = "Ange minst en gäst")
    @Max(value = 20, message = "Våra stugor rymmer som flest 20 gäster")
    private int numberOfGuests;

    @Size(max = 255, message = "Meddelandet får vara som högst 255 tecken långt")
    private String guestComment;

    private LocalDate bookedAt;

    // Set bookedAt date and calculate total price after the entity has been populated with all its other values
    @PrePersist
    @PreUpdate
    private void setBookedAtAndCalculateTotalPrice() {
        if (bookedAt == null) {
            bookedAt = LocalDate.now();
        }

        if (cabin != null && startDate != null && endDate != null && startDate.isBefore(endDate)) {
            long days = ChronoUnit.DAYS.between(startDate, endDate);
            totalPrice = cabin.getDailyPrice().multiply(BigDecimal.valueOf(days));
        } else {
            totalPrice = BigDecimal.ZERO;
        }
    }
}
