package com.movie.booking_service.service;

import com.movie.booking_service.dto.BookingRequestDto;
import com.movie.booking_service.dto.BookingResponseDto;
import com.movie.booking_service.dto.BookingStatsDto;
import com.movie.booking_service.dto.SeatMapResponseDto;
import com.movie.booking_service.dto.SeatManifestDto;
import com.movie.booking_service.entity.BookingStatus;
import com.movie.booking_service.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookingService {

    // ─── Core booking operations ────────────────────────────────────────────────

    BookingResponseDto createBooking(BookingRequestDto requestDto, Long currentUserId);

    BookingResponseDto getBookingById(Long id, Long currentUserId, String currentUserRole);

    BookingResponseDto getBookingByReference(String bookingReference, Long currentUserId, String currentUserRole);

    Page<BookingResponseDto> getAllBookings(Pageable pageable);

    List<BookingResponseDto> getBookingsByUser(Long userId, Long currentUserId, String currentUserRole);

    List<BookingResponseDto> getBookingsByShowtime(Long showtimeId);

    List<BookingResponseDto> getBookingsByStatus(BookingStatus status);

    List<BookingResponseDto> getBookingsByMovie(Long movieId);

    List<BookingResponseDto> getBookingsByTheater(Long theaterId);

    // ─── Status management (admin/owner only) ──────────────────────────────────

    BookingResponseDto confirmBooking(Long id, String currentUserRole);

    BookingResponseDto cancelBooking(Long id, Long currentUserId, String currentUserRole);

    BookingResponseDto updatePaymentStatus(Long id, PaymentStatus paymentStatus, Long currentUserId, String currentUserRole);

    // ─── Seat map ───────────────────────────────────────────────────────────────

    SeatMapResponseDto getSeatMap(Long showtimeId);
    List<SeatManifestDto> getShowtimeManifest(Long showtimeId);

    // ─── Statistics ─────────────────────────────────────────────────────────────

    BookingStatsDto getTheaterStats(Long theaterId);

    BookingStatsDto getMovieStats(Long movieId);
}