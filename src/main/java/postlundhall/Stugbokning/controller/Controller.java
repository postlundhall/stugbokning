package postlundhall.Stugbokning.controller;

import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;
import postlundhall.Stugbokning.dto.BookingRequestDto;
import postlundhall.Stugbokning.dto.BookingResponseDto;
import postlundhall.Stugbokning.model.Booking;
import postlundhall.Stugbokning.model.Cabin;
import postlundhall.Stugbokning.repository.BookingRepository;
import postlundhall.Stugbokning.repository.CabinRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class Controller {

    private final BookingRepository bookingRepo;
    private final CabinRepository cabinRepo;

    public Controller(BookingRepository bookingRepo, CabinRepository cabinRepo) {
        this.bookingRepo = bookingRepo;
        this.cabinRepo = cabinRepo;
    }

    // List every cabin
    @GetMapping("/cabins")
    public List<Cabin> getCabins() {
        return cabinRepo.findAll();
    }

    // List every booking
    @GetMapping("/bookings")
    @Transactional(readOnly = true)
    public ResponseEntity<List<BookingResponseDto>> getAllBookings() {
        List<BookingResponseDto> bookings = bookingRepo.findAll().stream()
                .map(booking -> new BookingResponseDto(
                        booking.getId(),
                        booking.getGuestName(),
                        booking.getEmail(),
                        booking.getCabin().getName(),
                        booking.getFromDate(),
                        booking.getToDate(),
                        booking.getNumberOfGuests(),
                        booking.getGuestComment(),
                        booking.getTotalPrice(),
                        booking.getBookedAt()
                ))
                .toList();

        return ResponseEntity.ok(bookings);
    }

    // In case of conflicts with existing booking:
    // find nearest date when the cabin is available for the requested number of days.
    private LocalDate findNextAvailableDate(Long cabinId, LocalDate requestedFrom, LocalDate requestedTo) {
        int nightsNeeded = (int) ChronoUnit.DAYS.between(requestedFrom, requestedTo);

        // Look for an opportunity up to 2 years away
        LocalDate searchHorizon = LocalDate.now().plusYears(2);
        LocalDate candidate = LocalDate.now().plusDays(1); // By default, start looking from tomorrow's date
        if (requestedFrom.isAfter(candidate)) {
            candidate = requestedFrom;                               // Further ahead if guest requested so
        }

        // Iterate through potential candidate periods
        while (candidate.isBefore(searchHorizon)) {
            LocalDate candidateEnd = candidate.plusDays(nightsNeeded);

            // find the latest end date that conflicts with current candidate period
            LocalDate latestBlockingEnd = bookingRepo.findLatestEndDateBefore(
                    cabinId, candidate, candidateEnd);

            // Free opportunity found if no bookings have an end date after the candidate period
            if (latestBlockingEnd == null || latestBlockingEnd.isBefore(candidate)) {
                return candidate;
            }
            // If no opportunity found, continue from the next day
            candidate = latestBlockingEnd.plusDays(1);
        }

        return null; // if no opportunities are found within the next 2 years
    }

    // Book cabin with some validation
    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequestDto req) {

        if (!req.isValidDateRange()) {
            return ResponseEntity.badRequest().body("Slutdatum måste vara efter startdatum");
        }

        Cabin cabin = cabinRepo.findById(req.cabinId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stuga finns inte"));

        if (req.numberOfGuests() > cabin.getGuestCapacity()) {
            return ResponseEntity.badRequest()
                    .body("För många gäster. Max %d gäster".formatted(cabin.getGuestCapacity()));
        }

        boolean conflict = bookingRepo.existsOverlappingBooking(
                req.cabinId(), req.fromDate(), req.toDate()
        );

        // If requested dates conflic with an existing booking, inform conflict and suggest nearest available date
        // when the cabin is available for the same duration.
        if (conflict) {
            LocalDate next = findNextAvailableDate(req.cabinId(), req.fromDate(), req.toDate());
            int days = (int) ChronoUnit.DAYS.between(req.fromDate(), req.toDate());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(("Tyvärr är stugan upptagen vid önskade datumet. " +
                    "Nästa tillfälle då stugan är tillgänglig %d nätter i rad är %s.").formatted(days, next));
        }
        Booking booking = Booking.builder()
                .guestName(req.guestName())
                .email(req.email())
                .cabin(cabin)
                .fromDate(req.fromDate())
                .toDate(req.toDate())
                .numberOfGuests(req.numberOfGuests())
                .guestComment(req.guestComment())
                .build();

        Booking saved = bookingRepo.save(booking);

        BookingResponseDto response = new BookingResponseDto(
                saved.getId(),
                saved.getGuestName(),
                saved.getEmail(),
                saved.getCabin().getName(),
                saved.getFromDate(),
                saved.getToDate(),
                saved.getNumberOfGuests(),
                saved.getGuestComment(),
                saved.getTotalPrice(),
                saved.getBookedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
