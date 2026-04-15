package com.movie.booking_service.controller;

import com.movie.booking_service.dto.*;
import com.movie.booking_service.entity.BookingStatus;
import com.movie.booking_service.entity.PaymentStatus;
import com.movie.booking_service.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "APIs for managing movie ticket bookings")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;

    // ─── Create ─────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create booking", description = "Books seats for a showtime. userId is derived from JWT.")
    public ResponseEntity<BookingResponseDto> createBooking(
            @Valid @RequestBody BookingRequestDto requestDto,
            @RequestHeader("X-User-Id") Long currentUserId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(requestDto, currentUserId));
    }

    // ─── Read ─────────────────────────────────────────────────────────────────-

    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID", description = "Returns a booking. Users can only see their own.")
    public ResponseEntity<BookingResponseDto> getBookingById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        return ResponseEntity.ok(bookingService.getBookingById(id, currentUserId, currentUserRole));
    }

    @GetMapping("/reference/{ref}")
    @Operation(summary = "Get booking by reference", description = "Returns a booking by its reference code.")
    public ResponseEntity<BookingResponseDto> getBookingByReference(
            @PathVariable String ref,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        return ResponseEntity.ok(bookingService.getBookingByReference(ref, currentUserId, currentUserRole));
    }

    @GetMapping
    @Operation(summary = "Get all bookings (Admin)", description = "Paginated list of all bookings. Admin only.")
    public ResponseEntity<Page<BookingResponseDto>> getAllBookings(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(bookingService.getAllBookings(pageable));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get bookings by user", description = "Returns bookings for a user. Users can only see their own.")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        return ResponseEntity.ok(bookingService.getBookingsByUser(userId, currentUserId, currentUserRole));
    }

    @GetMapping("/my-bookings")
    @Operation(summary = "Get my bookings", description = "Returns all bookings for the currently authenticated user.")
    public ResponseEntity<List<BookingResponseDto>> getMyBookings(
            @RequestHeader("X-User-Id") Long currentUserId) {

        return ResponseEntity.ok(bookingService.getBookingsByUser(currentUserId, currentUserId, "CUSTOMER"));
    }

    @GetMapping("/showtime/{showtimeId}")
    @Operation(summary = "Get bookings by showtime", description = "Admin/Owner only.")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByShowtime(
            @PathVariable Long showtimeId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole) && !"THEATER_OWNER".equals(currentUserRole)
                && !"THEATER_MANAGER".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getBookingsByShowtime(showtimeId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get bookings by status", description = "Admin only.")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByStatus(
            @PathVariable BookingStatus status,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getBookingsByStatus(status));
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get bookings by movie", description = "Admin/Owner only.")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByMovie(
            @PathVariable Long movieId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole) && !"THEATER_OWNER".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getBookingsByMovie(movieId));
    }

    @GetMapping("/theater/{theaterId}")
    @Operation(summary = "Get bookings by theater", description = "Admin/Owner only.")
    public ResponseEntity<List<BookingResponseDto>> getBookingsByTheater(
            @PathVariable Long theaterId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole) && !"THEATER_OWNER".equals(currentUserRole)
                && !"THEATER_MANAGER".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getBookingsByTheater(theaterId));
    }

    // ─── Status management ────────────────────────────────────────────────────

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Confirm booking", description = "Admin/Owner only.")
    public ResponseEntity<BookingResponseDto> confirmBooking(
            @PathVariable Long id,
            @RequestHeader("X-User-Role") String currentUserRole) {

        return ResponseEntity.ok(bookingService.confirmBooking(id, currentUserRole));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel booking", description = "Users can cancel their own; Admin/Owner can cancel any.")
    public ResponseEntity<BookingResponseDto> cancelBooking(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        return ResponseEntity.ok(bookingService.cancelBooking(id, currentUserId, currentUserRole));
    }

    @PatchMapping("/{id}/payment")
    @Operation(summary = "Update payment status", description = "Allow users to pay their own bookings, and Admins to manage any.")
    public ResponseEntity<BookingResponseDto> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus paymentStatus,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        return ResponseEntity.ok(bookingService.updatePaymentStatus(id, paymentStatus, currentUserId, currentUserRole));
    }

    // ─── Seat Map (public-ish — any authenticated user) ──────────────────────

    @GetMapping("/showtimes/{showtimeId}/seats")
    @Operation(summary = "Get seat map", description = "Returns occupied and available seats for a showtime.")
    public ResponseEntity<SeatMapResponseDto> getSeatMap(@PathVariable Long showtimeId) {
        return ResponseEntity.ok(bookingService.getSeatMap(showtimeId));
    }

    @GetMapping("/showtimes/{showtimeId}/manifest")
    @Operation(summary = "Get showtime map manifest", description = "Admin/Owner/Manager can view who booked what seat")
    public ResponseEntity<List<SeatManifestDto>> getShowtimeManifest(
            @PathVariable Long showtimeId,
            @RequestHeader("X-User-Role") String currentUserRole) {
        
        if (!"ADMIN".equals(currentUserRole) && !"THEATER_OWNER".equals(currentUserRole)
                && !"THEATER_MANAGER".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getShowtimeManifest(showtimeId));
    }

    // ─── Statistics ───────────────────────────────────────────────────────────

    @GetMapping("/stats/theater/{theaterId}")
    @Operation(summary = "Theater booking stats", description = "Revenue and occupancy stats. Owner/Admin only.")
    public ResponseEntity<BookingStatsDto> getTheaterStats(
            @PathVariable Long theaterId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole) && !"THEATER_OWNER".equals(currentUserRole)
                && !"THEATER_MANAGER".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getTheaterStats(theaterId));
    }

    @GetMapping("/stats/movie/{movieId}")
    @Operation(summary = "Movie booking stats", description = "Revenue and seats-sold stats. Admin only.")
    public ResponseEntity<BookingStatsDto> getMovieStats(
            @PathVariable Long movieId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(bookingService.getMovieStats(movieId));
    }
}
