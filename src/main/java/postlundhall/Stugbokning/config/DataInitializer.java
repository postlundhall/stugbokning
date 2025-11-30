package postlundhall.Stugbokning.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import postlundhall.Stugbokning.model.Cabin;
import postlundhall.Stugbokning.model.Booking;
import postlundhall.Stugbokning.repository.BookingRepository;
import postlundhall.Stugbokning.repository.CabinRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    // Initialize users for testing purposes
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
                        .dailyPrice(new BigDecimal("1990.00"))
                        .guestCapacity(6)
                        .bedroomCount(3)
                        .bathroomCount(1)
                        .sizeSqm(90)
                        .petsPermitted(true) // Passar för Herr Nilsson och Lilla Gubben
                        .build());

                var emilStugan = cabinRepo.save(Cabin.builder()
                        .name("Emils stuga")
                        .description("Rustik stuga på landet med skratt, hyss och charmiga gårdsdetaljer")
                        .dailyPrice(new BigDecimal("1590.00"))
                        .guestCapacity(4)
                        .bedroomCount(2)
                        .bathroomCount(1)
                        .sizeSqm(70)
                        .petsPermitted(false)
                        .build());

                var ronjaStugan = cabinRepo.save(Cabin.builder()
                        .name("Ronjas stuga")
                        .description("Mysig skogsstuga med sagolik utsikt och naturen precis utanför dörren")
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
                            .fromDate(LocalDate.of(2026, 7, 1))
                            .toDate(LocalDate.of(2026, 7, 7))
                            .numberOfGuests(3)
                            .guestComment("Vi ser fram emot lek, äventyr och massor av glass!")
                            .bookedAt(LocalDate.now())
                            .build());
                }
            }
        };
    }
}