package postlundhall.stugbokning2.Config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import postlundhall.stugbokning2.Model.Booking;
import postlundhall.stugbokning2.Model.Cabin;
import postlundhall.stugbokning2.Repository.BookingRepository;
import postlundhall.stugbokning2.Repository.CabinRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    // Initializer users for testing purposes
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        var admin = User.withUsername("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

        var user = User.withUsername("user")
                .password(encoder.encode("user123"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }

    // Initialize cabins for testing purposes
    @Bean
    CommandLineRunner initData(CabinRepository cabinRepo, BookingRepository bookingRepo) {
        return args -> {
            // Create cabins if none registered
            if (cabinRepo.count() == 0) {
                var pippiStugan = cabinRepo.save(Cabin.builder()
                        .name("Pippis stuga")
                        .description("Färgglad stuga med stora äventyrshörn och plats för alla vänner och husdjur." +
                                " Håll utkik efter Herr Nilsson och Lilla gubben\"")
                        .location("Småland, nära en lantlig by med stora ekar")
                        .dailyPrice(new BigDecimal("1990.00"))
                        .guestCapacity(8)
                        .bedroomCount(4)
                        .bathroomCount(2)
                        .sizeSqm(138)
                        .petsPermitted(true)
                        .build());

                var emilStugan = cabinRepo.save(Cabin.builder()
                        .name("Emils stuga")
                        .description("Rustik stuga på landet med skratt, hyss och charmiga gårdsdetaljer")
                        .location("Katthult, Lönneberga — omgiven av åkrar och gärdsgårdar")
                        .dailyPrice(new BigDecimal("1720.00"))
                        .guestCapacity(2)
                        .bedroomCount(1)
                        .bathroomCount(1)
                        .sizeSqm(56)
                        .petsPermitted(false)
                        .build());

                var ronjaStugan = cabinRepo.save(Cabin.builder()
                        .name("Ronjas stuga")
                        .description("Mysig skogsstuga med sagolik utsikt och naturen precis utanför dörren")
                        .location("Tjocka Mattisskogen — djup skog med mossiga stigar")
                        .dailyPrice(new BigDecimal("2390.00"))
                        .guestCapacity(8)
                        .bedroomCount(4)
                        .bathroomCount(2)
                        .sizeSqm(130)
                        .petsPermitted(true)
                        .build());

                var mumintrollensStuga = cabinRepo.save(Cabin.builder()
                        .name("Mumintrollens stuga")
                        .description("Ljus och luftig stuga vid vattnet med plats för hela familjen och magiska små äventyr")
                        .location("En lugn dal vid vattnet — inspirerad av Mumindalen")
                        .dailyPrice(new BigDecimal("3590.00"))
                        .guestCapacity(10)
                        .bedroomCount(5)
                        .bathroomCount(3)
                        .sizeSqm(190)
                        .petsPermitted(true)
                        .build());

                // Create booking if none registered
                if (bookingRepo.count() == 0) {
                    bookingRepo.save(Booking.builder()
                            .cabin(pippiStugan)
                            .guestName("Pippi Långstrump")
                            .email("pippi@villa-villekulla.se")
                            .startDate(LocalDate.of(2026, 7, 1))
                            .endDate(LocalDate.of(2026, 7, 7))
                            .numberOfGuests(3)
                            .guestComment("Vi ser fram emot lek, äventyr och massor av glass!")
                            .bookedAt(LocalDate.now())
                            .build());
                }
            }
        };
    }
}
