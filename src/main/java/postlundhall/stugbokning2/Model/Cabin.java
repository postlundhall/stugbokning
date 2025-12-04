package postlundhall.stugbokning2.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cabin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    private String location;

    @Column(precision = 9, scale = 4)
    @Min(value = 100, message = "Pris per natt kan som lägst vara 100kr" )
    @Max(value = 10000, message = "Pris per natt kan som högst vara 10000kr" )
    private BigDecimal dailyPrice;

    private int sizeSqm;

    @Min(value = 1, message = "Våra stugor har som lägst 1 sovrum")
    @Max(value = 10, message = "Våra stugor har som högst 10 sovrum")
    private int bedroomCount;

    @Min(value = 0)
    @Max(value = 4, message = "Våra stugor har som högst 4 badrum")
    private int bathroomCount;

    private boolean petsPermitted;

    @Min(value = 1, message = "Ange minst en gäst")
    @Max(value = 20, message = "Våra stugor rymmer som flest 20 gäster")
    private int guestCapacity;
}
