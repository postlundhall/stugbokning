package postlundhall.stugbokning2.Service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import postlundhall.stugbokning2.Model.Booking;
import postlundhall.stugbokning2.Model.Cabin;
import postlundhall.stugbokning2.Repository.BookingRepository;
import postlundhall.stugbokning2.Repository.CabinRepository;
import postlundhall.stugbokning2.dto.BookingRequestDto;
import postlundhall.stugbokning2.dto.BookingResponseDto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceImpl implements Service {
    private final BookingRepository bookingRepo;
    private final CabinRepository cabinRepo;

    /**
     * Fetches all cabins from the database into a list.
     * @return Cabin-entities
     */
    @Override
    public List<Cabin> getAllCabins() {
        return cabinRepo.findAll();
    }

    /**
     * Fetches all bookings from the database.
     * Each {@link Booking} is mapped to an API safe {@link BookingResponseDto} object.
     * @return list of the {@link BookingResponseDto} objects
     */
    @Override
    public List<BookingResponseDto> getAllBookingsDto() {
        return bookingRepo.findAll().stream()
                .map(this::toResponseDto)
                .toList();
    }

    /**
     * Finds the next suitable date if booking conflicts with an existing booking.
     * If a conflicting booking is found, looks at a potential candidate period from the day after
     * the conflicting endDate. Iterates until a non-conflicting candidate period is found,
     * or until max limit 2 years away is reached.
     *
     * @param cabinId ID of the requested {@link Cabin} entity
     * @param requestedStart Requested start date for the booking
     * @param requestedEnd  Requested end date for the booking
     * @return a later suitable date when the cabin can be booked for the same duration,
     * or null if none found within the next 2 years.
     */
    private LocalDate findNextAvailableDate(Long cabinId, LocalDate requestedStart, LocalDate requestedEnd) {
    int durationDays = (int) ChronoUnit.DAYS.between(requestedStart, requestedEnd);

    // Assign maximum search horizon
    LocalDate searchHorizon = LocalDate.now().plusYears(2);

    // Assign potential candidate period
    LocalDate candidate = LocalDate.now().plusDays(1); // By default, start looking from tomorrow's date
    if (requestedStart.isAfter(candidate)) {
        candidate = requestedStart;                              // Further ahead if guest requested so
    }

    // Iterate through candidate periods
    while (candidate.isBefore(searchHorizon)) {
        LocalDate candidateEnd = candidate.plusDays(durationDays);

        // Find the end date of the latest booking
        // that starts before the currently examined candidate period
        LocalDate latestBlockingEnd = bookingRepo.findLatestEndDateBefore(
                cabinId, candidate, candidateEnd);

        // If the latest existing booking does not extend into the candidate period, a free opportunity is found
        if (latestBlockingEnd == null || !latestBlockingEnd.isAfter(candidate)) {
            return candidate;
        }
        // If no opportunity is found, continue from the day after latestBlockingEnd
        candidate = latestBlockingEnd.plusDays(1);
    }

        return null; // if no opportunities are found within the next 2 years
    }

    /**
     * Creates booking for a booking request.
     * Booking is created only if validation rules are satisfied and requested cabin dates are available.
     * In the case of conflicting dates, informs the earliest available date with the same booking duration.
     * @param req the request's {@link BookingRequestDto}
     * @return {@link ResponseEntity} containing booking details, or error details.
     */
    @Override
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequestDto req) {

        // Validate request parameters
        if (!req.isValidDateRange()) {
            return ResponseEntity.badRequest().body("Slutdatum måste vara efter startdatum");
        }
        Cabin cabin = cabinRepo.findById(req.cabinId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stugan finns inte"));

        if (req.numberOfGuests() > cabin.getGuestCapacity()) {
            return ResponseEntity.badRequest()
                    .body("För många gäster. Max %d gäster".formatted(cabin.getGuestCapacity()));
        }
        boolean conflict = bookingRepo.existsOverlappingBooking(
                req.cabinId(), req.startDate(), req.endDate()
        );

        // if requested dates conflict with an existing booking, inform conflict and suggest nearest available date
        // when the cabin is available for the same duration.
        if (conflict) {
            LocalDate next = findNextAvailableDate(req.cabinId(), req.startDate(), req.endDate());
            int days = (int) ChronoUnit.DAYS.between(req.startDate(), req.endDate());
            String message = "Tyvärr är stugan upptagen vid önskade datumet. " +
                    "Nästa tillfälle då stugan är tillgänglig %d nätter i rad är %s.".formatted(days, next);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
        }

        // Create booking
        Booking booking = Booking.builder()
                .guestName(req.guestName())
                .email(req.email())
                .cabin(cabin)
                .startDate(req.startDate())
                .endDate(req.endDate())
                .numberOfGuests(req.numberOfGuests())
                .guestComment(req.guestComment())
                .build();

        // Save booking
        Booking saved = bookingRepo.save(booking);

        // Send response with DTO
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponseDto(saved));
    }

    /**
     * Helps create a ResponseDto from a booking entity.
     * @param b the booking entity
     * @return the corresponding ResponseDto
     */
    private BookingResponseDto toResponseDto(Booking b) {
        return new BookingResponseDto(
                b.getId(),
                b.getGuestName(),
                b.getEmail(),
                b.getCabin().getName(),
                b.getStartDate(),
                b.getEndDate(),
                b.getNumberOfGuests(),
                b.getGuestComment(),
                b.getTotalPrice(),
                b.getBookedAt()
        );
    }
}
