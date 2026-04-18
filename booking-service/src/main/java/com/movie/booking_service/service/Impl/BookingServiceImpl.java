package com.movie.booking_service.service.Impl;

import com.movie.booking_service.client.MovieClient;
import com.movie.booking_service.client.TheaterClient;
import com.movie.booking_service.client.UserClient;
import com.movie.booking_service.dto.*;
import com.movie.booking_service.entity.*;
import com.movie.booking_service.exception.BookingNotFoundException;
import com.movie.booking_service.exception.InvalidBookingException;
import com.movie.booking_service.mapper.BookingMapper;
import com.movie.booking_service.repository.BookingRepository;
import com.movie.booking_service.repository.SeatReservationRepository;
import com.movie.booking_service.service.BookingService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository          bookingRepository;
    private final SeatReservationRepository  seatReservationRepository;
    private final BookingMapper              bookingMapper;
    private final UserClient                 userClient;
    private final MovieClient                movieClient;
    private final TheaterClient              theaterClient;

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE BOOKING
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public BookingResponseDto createBooking(BookingRequestDto requestDto, Long currentUserId) {
        log.info("Creating booking for user {} — showtime {}", currentUserId, requestDto.showtimeId());

        // 1. Verify showtime exists and has available seats
        Map<String, Object> showtimeData;
        try {
            showtimeData = theaterClient.getShowtimeById(requestDto.showtimeId());
        } catch (FeignException e) {
            throw new InvalidBookingException("Showtime not found with ID: " + requestDto.showtimeId());
        }

        Integer availableSeats = ((Number) showtimeData.get("availableSeats")).intValue();
        if (availableSeats < requestDto.numberOfSeats()) {
            throw new InvalidBookingException(
                    "Not enough seats available. Requested: " + requestDto.numberOfSeats()
                            + ", Available: " + availableSeats);
        }

        // 2. Validate showtime status
        String showtimeStatus = (String) showtimeData.get("status");
        if (!"SCHEDULED".equals(showtimeStatus) && !"OPEN".equals(showtimeStatus)) {
            throw new InvalidBookingException("This showtime is not available for booking (status: " + showtimeStatus + ")");
        }

        // 3. Parse requested seat labels — validate they are not already reserved
        List<String> requestedSeats = parseSeatLabels(requestDto.seatNumbers());
        if (!requestedSeats.isEmpty() && requestedSeats.size() != requestDto.numberOfSeats()) {
            throw new InvalidBookingException(
                    "Number of seat labels (" + requestedSeats.size()
                            + ") does not match numberOfSeats (" + requestDto.numberOfSeats() + ")");
        }

        if (!requestedSeats.isEmpty()) {
            List<String> alreadyReserved = seatReservationRepository.findReservedSeatLabels(requestDto.showtimeId(), com.movie.booking_service.entity.SeatStatus.RESERVED);
            List<String> conflicts = requestedSeats.stream()
                    .filter(alreadyReserved::contains)
                    .collect(Collectors.toList());
            if (!conflicts.isEmpty()) {
                throw new InvalidBookingException("Seats already reserved: " + conflicts);
            }
        }

        // 4. Extract pricing info
        Long movieId   = ((Number) showtimeData.get("movieId")).longValue();
        Long theaterId = ((Number) showtimeData.get("theaterId")).longValue();
        BigDecimal pricePerSeat = parseBigDecimal(showtimeData.get("pricePerSeat"));

        // 5. Verify showtime movie exists
        try {
            movieClient.getMovieById(movieId);
        } catch (FeignException e) {
            throw new InvalidBookingException("Movie not found with ID: " + movieId);
        }

        // 6. Reserve seats in showtime service (updates availableSeats count)
        try {
            theaterClient.reserveSeats(requestDto.showtimeId(), requestDto.numberOfSeats());
        } catch (FeignException e) {
            throw new InvalidBookingException("Failed to reserve seats: " + e.getMessage());
        }

        // 7. Calculate total � prefer frontend-provided amount (uses accurate category pricing),
        //    fall back to backend calculation using priceOffset from seatLayoutConfig
        BigDecimal totalAmount;
        if (requestDto.totalAmount() != null && requestDto.totalAmount().compareTo(BigDecimal.ZERO) > 0) {
            totalAmount = requestDto.totalAmount().setScale(2, RoundingMode.HALF_UP);
            log.info("Using frontend-calculated totalAmount: {}", totalAmount);
        } else {
            totalAmount = pricePerSeat.multiply(BigDecimal.valueOf(requestDto.numberOfSeats()));
            String configJson = (String) showtimeData.get("seatLayoutConfig");
            if (configJson != null && !configJson.trim().isEmpty() && !requestedSeats.isEmpty()) {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode root = mapper.readTree(configJson);
                    if (root.has("layout")) {
                        totalAmount = BigDecimal.ZERO;
                        for (String seat : requestedSeats) {
                            String rowChar = seat.replaceAll("[0-9]", "");
                            BigDecimal seatPrice = pricePerSeat;
                            for (JsonNode rowNode : root.get("layout")) {
                                if (rowNode.get("row").asText().equals(rowChar)) {
                                    if (rowNode.has("priceOffset")) {
                                        seatPrice = seatPrice.add(BigDecimal.valueOf(rowNode.get("priceOffset").asDouble()));
                                    }
                                    break;
                                }
                            }
                            totalAmount = totalAmount.add(seatPrice);
                        }
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse seatLayoutConfig, using base price: {}", e.getMessage());
                }
            }
        }

        boolean isBoxOffice = "OFFLINE_BOXOFFICE".equalsIgnoreCase(requestDto.specialRequests());

        Booking booking = Booking.builder()
                .bookingReference(generateBookingReference())
                .userId(currentUserId)
                .showtimeId(requestDto.showtimeId())
                .movieId(movieId)
                .theaterId(theaterId)
                .numberOfSeats(requestDto.numberOfSeats())
                .totalAmount(totalAmount)
                .status(isBoxOffice ? BookingStatus.CONFIRMED : BookingStatus.PENDING)
                .paymentStatus(isBoxOffice ? PaymentStatus.PAID : PaymentStatus.PENDING)
                .bookingDateTime(LocalDateTime.now())
                .seatNumbers(requestDto.seatNumbers())
                .specialRequests(requestDto.specialRequests())
                .build();

        Booking savedBooking;
        try {
            savedBooking = bookingRepository.save(booking);
        } catch (DataIntegrityViolationException e) {
            // Rollback the seat reservation since booking failed
            try { theaterClient.releaseSeats(requestDto.showtimeId(), requestDto.numberOfSeats()); }
            catch (Exception ex) { log.warn("Failed to rollback seat reservation: {}", ex.getMessage()); }
            throw new InvalidBookingException("Booking creation failed due to a conflict — please try again");
        }

        // 8. Persist individual seat reservations (with DB-level unique constraint)
        if (!requestedSeats.isEmpty()) {
            List<SeatReservation> seatReservations = requestedSeats.stream()
                    .map(label -> SeatReservation.builder()
                            .showtimeId(requestDto.showtimeId())
                            .seatLabel(label)
                            .bookingId(savedBooking.getId())
                            .status(SeatStatus.RESERVED)
                            .build())
                    .collect(Collectors.toList());
            try {
                seatReservationRepository.saveAll(seatReservations);
            } catch (DataIntegrityViolationException e) {
                // The DB constraint caught a double-booking — rollback everything
                bookingRepository.delete(savedBooking);
                try { theaterClient.releaseSeats(requestDto.showtimeId(), requestDto.numberOfSeats()); }
                catch (Exception ex) { log.warn("Failed to rollback seat reservation: {}", ex.getMessage()); }
                throw new InvalidBookingException("One or more seats were already taken — please select different seats");
            }
        }

        log.info("Booking {} created for user {} — {} seats at showtime {}",
                savedBooking.getBookingReference(), currentUserId, requestDto.numberOfSeats(), requestDto.showtimeId());

        return bookingMapper.toDto(savedBooking);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ OPERATIONS (with access control)
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDto getBookingById(Long id, Long currentUserId, String currentUserRole) {
        Booking booking = findBookingOrThrow(id);
        assertCanAccessBooking(booking, currentUserId, currentUserRole);
        return bookingMapper.toDto(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDto getBookingByReference(String ref, Long currentUserId, String currentUserRole) {
        Booking booking = bookingRepository.findByBookingReference(ref)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with reference: " + ref));
        assertCanAccessBooking(booking, currentUserId, currentUserRole);
        return bookingMapper.toDto(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookingResponseDto> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable).map(bookingMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingsByUser(Long userId, Long currentUserId, String currentUserRole) {
        if (!isAdminOrOwner(currentUserRole) && !currentUserId.equals(userId)) {
            throw new InvalidBookingException("You can only view your own bookings");
        }
        return bookingRepository.findByUserId(userId).stream()
                .map(bookingMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingsByShowtime(Long showtimeId) {
        return bookingRepository.findByShowtimeId(showtimeId).stream()
                .map(bookingMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status).stream()
                .map(bookingMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingsByMovie(Long movieId) {
        return bookingRepository.findByMovieId(movieId).stream()
                .map(bookingMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getBookingsByTheater(Long theaterId) {
        return bookingRepository.findByTheaterId(theaterId).stream()
                .map(bookingMapper::toDto).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STATUS MANAGEMENT
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    public BookingResponseDto confirmBooking(Long id, String currentUserRole) {
        if (!isAdminOrOwner(currentUserRole)) {
            throw new InvalidBookingException("Only ADMIN or THEATER_OWNER can confirm bookings");
        }
        Booking booking = findBookingOrThrow(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingException("Only PENDING bookings can be confirmed");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Override
    public BookingResponseDto cancelBooking(Long id, Long currentUserId, String currentUserRole) {
        Booking booking = findBookingOrThrow(id);
        assertCanAccessBooking(booking, currentUserId, currentUserRole);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingException("Booking is already cancelled");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new InvalidBookingException("Completed bookings cannot be cancelled");
        }

        // Release physical seats back in theater-service
        try {
            theaterClient.releaseSeats(booking.getShowtimeId(), booking.getNumberOfSeats());
        } catch (FeignException e) {
            log.warn("Failed to release seats for booking {}: {}", id, e.getMessage());
        }

        // Release seat reservations by deleting them (avoids UK_showtime_seat constraint violations on re-book)
        List<SeatReservation> reservations = seatReservationRepository.findByBookingId(id);
        seatReservationRepository.deleteAll(reservations);

        booking.setStatus(BookingStatus.CANCELLED);
        if (booking.getPaymentStatus() == PaymentStatus.PAID) {
            booking.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        log.info("Booking {} cancelled by user {}", id, currentUserId);
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    @Override
    public BookingResponseDto updatePaymentStatus(Long id, PaymentStatus paymentStatus, Long currentUserId, String currentUserRole) {
        Booking booking = findBookingOrThrow(id);
        if (!isAdminOrOwner(currentUserRole) && !booking.getUserId().equals(currentUserId)) {
            throw new InvalidBookingException("Only ADMIN, THEATER_OWNER, or the Booking Owner can update payment status");
        }
        booking.setPaymentStatus(paymentStatus);
        if (paymentStatus == PaymentStatus.PAID && booking.getStatus() == BookingStatus.PENDING) {
            booking.setStatus(BookingStatus.CONFIRMED);
        }
        return bookingMapper.toDto(bookingRepository.save(booking));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SEAT MAP
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public SeatMapResponseDto getSeatMap(Long showtimeId) {
        log.info("Building seat map for showtime {}", showtimeId);

        // Fetch showtime details via Feign — returns a LinkedHashMap
        Map<String, Object> showtimeData;
        try {
            showtimeData = theaterClient.getShowtimeById(showtimeId);
        } catch (FeignException e) {
            throw new InvalidBookingException("Showtime not found with ID: " + showtimeId);
        }

        if (showtimeData == null) {
            throw new InvalidBookingException("Showtime data is null for ID: " + showtimeId);
        }

        // Null-safe extraction — Jackson 3 / Spring Boot 4 may use different numeric types
        Object totalSeatsObj = showtimeData.get("totalSeats");
        if (totalSeatsObj == null) {
            throw new InvalidBookingException("Showtime " + showtimeId + " has no totalSeats configured");
        }
        int totalSeats = ((Number) totalSeatsObj).intValue();

        String configJson = (String) showtimeData.get("seatLayoutConfig");

        // Build actual seat lists from the reservation repository (source of truth)
        List<String> reservedLabels  = seatReservationRepository.findReservedSeatLabels(showtimeId, com.movie.booking_service.entity.SeatStatus.RESERVED);
        List<String> allLabels       = generateAllSeatLabels(totalSeats, configJson);
        List<String> availableLabels = allLabels.stream()
                .filter(l -> !reservedLabels.contains(l))
                .collect(Collectors.toList());

        // Compute real available count from reservation state (more accurate than cached field)
        int realAvailable = availableLabels.size();

        return new SeatMapResponseDto(
                showtimeId,
                totalSeats,
                realAvailable,
                reservedLabels.size(),
                reservedLabels,
                availableLabels
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STATISTICS
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public BookingStatsDto getTheaterStats(Long theaterId) {
        log.info("Computing stats for theater {}", theaterId);

        long totalBookings     = bookingRepository.countByTheaterId(theaterId);
        long confirmed         = bookingRepository.countByTheaterIdAndStatus(theaterId, BookingStatus.CONFIRMED);
        long cancelled         = bookingRepository.countByTheaterIdAndStatus(theaterId, BookingStatus.CANCELLED);
        BigDecimal revenue     = bookingRepository.sumRevenueByTheaterId(theaterId);
        Long seatsBooked       = bookingRepository.sumSeatsBookedByTheaterId(theaterId);

        return new BookingStatsDto(
                theaterId, "Theater #" + theaterId,
                totalBookings, confirmed, cancelled,
                seatsBooked != null ? seatsBooked : 0L,
                revenue != null ? revenue : BigDecimal.ZERO,
                totalBookings > 0 ? (confirmed * 100.0 / totalBookings) : 0.0
        );
    }

    @Override
    @Transactional(readOnly = true)
    public BookingStatsDto getMovieStats(Long movieId) {
        log.info("Computing stats for movie {}", movieId);

        long totalBookings = bookingRepository.countByMovieId(movieId);
        long confirmed     = bookingRepository.findByMovieId(movieId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        long cancelled     = bookingRepository.findByMovieId(movieId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();
        BigDecimal revenue = bookingRepository.sumRevenueByMovieId(movieId);
        Long seatsBooked   = bookingRepository.sumSeatsBookedByMovieId(movieId);

        return new BookingStatsDto(
                movieId, "Movie #" + movieId,
                totalBookings, confirmed, cancelled,
                seatsBooked != null ? seatsBooked : 0L,
                revenue != null ? revenue : BigDecimal.ZERO,
                totalBookings > 0 ? (confirmed * 100.0 / totalBookings) : 0.0
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatManifestDto> getShowtimeManifest(Long showtimeId) {
        log.info("Generating manifest for showtime {}", showtimeId);

        List<SeatReservation> reservations = seatReservationRepository.findByShowtimeId(showtimeId);
        List<SeatManifestDto> manifest = new ArrayList<>();

        for (SeatReservation res : reservations) {
            String userName = "Unknown";
            String userEmail = "Unknown";
            String bookingRef = "N/A";
            Long userId = null;

            if (res.getBookingId() != null) {
                Optional<Booking> bookingOpt = bookingRepository.findById(res.getBookingId());
                if (bookingOpt.isPresent()) {
                    Booking b = bookingOpt.get();
                    bookingRef = b.getBookingReference();
                    userId = b.getUserId();
                    try {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> userData = (Map<String, Object>) userClient.getUserById(userId);
                        userName = userData.getOrDefault("firstName", "") + " " + userData.getOrDefault("lastName", "");
                        userEmail = (String) userData.get("email");
                    } catch (Exception e) {
                        log.warn("Failed to fetch user {} for manifest", userId);
                    }
                }
            }

            manifest.add(new SeatManifestDto(
                    res.getSeatLabel(),
                    res.getStatus().name(),
                    bookingRef,
                    userId,
                    userName.trim(),
                    userEmail
            ));
        }

        return manifest;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // AUTO EXPIRE SCHEDULED JOB
    // ─────────────────────────────────────────────────────────────────────────

    @Scheduled(fixedRate = 60000)
    public void autoExpirePendingBookings() {
        log.info("Running auto-expire job for PENDING bookings older than 5 minutes...");
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        List<Booking> pendingBookings = bookingRepository.findByStatus(BookingStatus.PENDING);
        
        for (Booking b : pendingBookings) {
            if (b.getBookingDateTime().isBefore(threshold)) {
                log.info("Auto-expiring abandoned booking {}", b.getId());
                try {
                    // We can just call cancelBooking but we must pass ADMIN role to bypass userId matching
                    cancelBooking(b.getId(), b.getUserId(), "ADMIN");
                } catch (Exception e) {
                    log.error("Failed to auto-expire booking {}: {}", b.getId(), e.getMessage());
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private Booking findBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with ID: " + id));
    }

    private void assertCanAccessBooking(Booking booking, Long currentUserId, String currentUserRole) {
        if (!isAdminOrOwner(currentUserRole) && !booking.getUserId().equals(currentUserId)) {
            throw new InvalidBookingException("You are not authorized to access this booking");
        }
    }

    private boolean isAdminOrOwner(String role) {
        return "ADMIN".equals(role) || "THEATER_OWNER".equals(role) || "THEATER_MANAGER".equals(role);
    }

    private String generateBookingReference() {
        return "BKG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private List<String> parseSeatLabels(String seatNumbers) {
        if (seatNumbers == null || seatNumbers.isBlank()) return Collections.emptyList();
        return Arrays.stream(seatNumbers.split("[,\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private BigDecimal parseBigDecimal(Object obj) {
        if (obj instanceof Integer i) return BigDecimal.valueOf(i);
        if (obj instanceof Double  d) return BigDecimal.valueOf(d).setScale(2, RoundingMode.HALF_UP);
        return new BigDecimal(obj.toString());
    }

    /**
     * Generates seat labels for a theater with config or standard layout.
     */
    private List<String> generateAllSeatLabels(int totalSeats, String configJson) {
        if (configJson != null && !configJson.trim().isEmpty()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(configJson);
                if (root.has("layout")) {
                    List<String> labels = new ArrayList<>();
                    JsonNode layoutNode = root.get("layout");
                    for (JsonNode rowNode : layoutNode) {
                        String rowChar = rowNode.get("row").asText();
                        int seats = rowNode.get("seats").asInt();
                        for (int s = 1; s <= seats; s++) {
                            labels.add(rowChar + s);
                        }
                    }
                    
                    if (root.has("blocked")) {
                        List<String> blocked = new ArrayList<>();
                        for (JsonNode b : root.get("blocked")) {
                            blocked.add(b.asText());
                        }
                        return labels.stream().filter(l -> !blocked.contains(l)).collect(Collectors.toList());
                    }
                    return labels;
                }
            } catch (Exception e) {
                log.warn("Failed to parse seatLayoutConfig, falling back to default. Error: {}", e.getMessage());
            }
        }
        
        List<String> labels = new ArrayList<>();
        int seatsPerRow = 10;
        int rows = (int) Math.ceil((double) totalSeats / seatsPerRow);
        for (int r = 0; r < rows && labels.size() < totalSeats; r++) {
            char rowChar = (char) ('A' + r);
            for (int s = 1; s <= seatsPerRow && labels.size() < totalSeats; s++) {
                labels.add("" + rowChar + s);
            }
        }
        return labels;
    }
}