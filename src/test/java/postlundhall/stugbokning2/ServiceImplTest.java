package postlundhall.stugbokning2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import postlundhall.stugbokning2.Model.Booking;
import postlundhall.stugbokning2.Model.Cabin;
import postlundhall.stugbokning2.Repository.BookingRepository;
import postlundhall.stugbokning2.Repository.CabinRepository;
import postlundhall.stugbokning2.Service.ServiceImpl;
import postlundhall.stugbokning2.dto.BookingRequestDto;
import postlundhall.stugbokning2.dto.BookingResponseDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CabinRepository cabinRepository;

    @InjectMocks
    private ServiceImpl bookingService;

    @Test
    void shouldCreateBookingWhenDatesAreFree() {
        // Given
        Cabin cabin = Cabin.builder()
                .id(1L)
                .name("Lilla Stugan")
                .dailyPrice(new BigDecimal("1200"))
                .guestCapacity(5)
                .build();

        when(cabinRepository.findById(1L)).thenReturn(Optional.of(cabin));
        when(bookingRepository.existsOverlappingBooking(1L,
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 5))).thenReturn(false);

        Booking savedBooking = Booking.builder()
                .id(99L)
                .cabin(cabin)
                .guestName("Kalle")
                .email("kalle@example.com")
                .startDate(LocalDate.of(2025, 8, 1))
                .endDate(LocalDate.of(2025, 8, 5))
                .numberOfGuests(3)
                .totalPrice(new BigDecimal("4800"))
                .build();

        when(bookingRepository.save(any(Booking.class))).thenReturn(savedBooking);

        BookingRequestDto request = new BookingRequestDto(
                "Kalle", "kalle@example.com", 1L,
                LocalDate.of(2025, 8, 1),
                LocalDate.of(2025, 8, 5),
                "Inga husdjur", 3
        );

        // When
        ResponseEntity<?> response = bookingService.createBooking(request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        BookingResponseDto body = (BookingResponseDto) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.guestName()).isEqualTo("Kalle");
        assertThat(body.totalPrice()).isEqualTo(new BigDecimal("4800"));
        assertThat(body.cabinName()).isEqualTo("Lilla Stugan");

        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void shouldReturnConflictAndSuggestNextDateWhenOverlapping() {
        // Given
        Cabin cabin = Cabin.builder().id(1L).name("Lilla Stugan").dailyPrice(BigDecimal.TEN).guestCapacity(5).build();

        when(cabinRepository.findById(1L)).thenReturn(Optional.of(cabin));
        when(bookingRepository.existsOverlappingBooking(anyLong(), any(), any())).thenReturn(true);

        // Simulate next free date 2026-03-11
        when(bookingRepository.findLatestEndDateBefore(eq(1L), any(), any()))
                .thenReturn(LocalDate.of(2026, 3, 10)); // block until March 10

        BookingRequestDto request = new BookingRequestDto(
                "Anna", "anna@example.com", 1L,
                LocalDate.of(2026, 3, 5),
                LocalDate.of(2026, 3, 9),
                null, 2
        );

        // When
        ResponseEntity<?> response = bookingService.createBooking(request);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        String message = (String) response.getBody();
        assertThat(message).contains("Nästa tillfälle");
        assertThat(message).contains("2026-03-11"); // day after blocking booking ends
    }

    @Test
    void shouldRejectTooManyGuests() {
        Cabin cabin = Cabin.builder().id(1L).guestCapacity(4).build();
        when(cabinRepository.findById(1L)).thenReturn(Optional.of(cabin));

        BookingRequestDto request = new BookingRequestDto(
                "TooMany", "toomany@example.com", 1L,
                LocalDate.of(2025, 9, 1),
                LocalDate.of(2025, 9, 5),
                "", 10
        );

        ResponseEntity<?> response = bookingService.createBooking(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).asString().contains("För många gäster");
    }
}