package postlundhall.Stugbokning.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cabin {
    @Version
    private long version;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    private String location;

    @Column(name="daily_price", precision = 12, scale = 4)
    @Min(value = 100, message = "Pris per natt kan vara som lägst 100kr")
    @Max(value = 10000, message = "Pris per natt kan vara som högst 10000kr")
    private BigDecimal dailyPrice;

    private int sizeSqm;
    @Min(value = 1, message = "Våra stugor har som lägst 1 sovrum")
    @Max(value = 10, message = "Våra stugor har som högst 10 sovrum")
    private int bedroomCount;

    @Max(value = 4, message = "Våra stugor har som högst 4 badrum")
    private int bathroomCount;
    private boolean petsPermitted;

    @Column(name="guest_capacity")
    @Min(value = 1, message = "Ange minst en gäst")
    @Max(value = 20, message = "Våra stugor rymmer som flest 20 gäster")
    private int guestCapacity;
}
