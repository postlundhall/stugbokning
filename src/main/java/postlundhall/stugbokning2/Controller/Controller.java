package postlundhall.stugbokning2.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import postlundhall.stugbokning2.Model.Booking;
import postlundhall.stugbokning2.Model.Cabin;
import postlundhall.stugbokning2.Service.Service;
import postlundhall.stugbokning2.dto.BookingRequestDto;
import postlundhall.stugbokning2.dto.BookingResponseDto;
import java.util.List;

/**
 * Controller handling Booking-creation (POST) and GET requests for {@link Booking} and {@link Cabin}.
 * <p>
 * <ul>
 *     <li>getAllCabins via "/cabins" endpoint</li>
 *     <li>getAllBookings "/bookings" endpoint</li>
 *     <li>Create new booking via "/bookings" endpoint</li>
 * </ul>
 * </p>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class Controller {

    // Initialize BookingService
    private final Service bookingService;

    @GetMapping("/cabins")
    public List<Cabin> getAllCabins() {
        return bookingService.getAllCabins();
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequestDto req) {
        return bookingService.createBooking(req);
    }

    @GetMapping("/bookings")
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getAllBookings() {
        return bookingService.getAllBookingsDto();
    }
}
