package postlundhall.stugbokning2.Service;

import org.springframework.http.ResponseEntity;
import postlundhall.stugbokning2.Model.Cabin;
import postlundhall.stugbokning2.dto.BookingRequestDto;
import postlundhall.stugbokning2.dto.BookingResponseDto;

import java.util.List;

public interface Service {
    List<Cabin> getAllCabins();
    List<BookingResponseDto> getAllBookingsDto();
    ResponseEntity<?> createBooking(BookingRequestDto req);
}
