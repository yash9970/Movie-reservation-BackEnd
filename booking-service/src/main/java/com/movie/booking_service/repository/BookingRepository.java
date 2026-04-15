package com.movie.booking_service.repository;

import com.movie.booking_service.entity.Booking;
import com.movie.booking_service.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findByUserId(Long userId);

    List<Booking> findByShowtimeId(Long showtimeId);

    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);

    List<Booking> findByMovieId(Long movieId);

    List<Booking> findByTheaterId(Long theaterId);

    Page<Booking> findAll(Pageable pageable);

    // ─── Stats Queries ─────────────────────────────────────────────────────────

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.theaterId = :theaterId AND b.status = :status")
    long countByTheaterIdAndStatus(@Param("theaterId") Long theaterId, @Param("status") BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.theaterId = :theaterId AND b.status = 'CONFIRMED'")
    BigDecimal sumRevenueByTheaterId(@Param("theaterId") Long theaterId);

    @Query("SELECT COALESCE(SUM(b.numberOfSeats), 0) FROM Booking b WHERE b.theaterId = :theaterId AND b.status = 'CONFIRMED'")
    Long sumSeatsBookedByTheaterId(@Param("theaterId") Long theaterId);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.movieId = :movieId AND b.status = 'CONFIRMED'")
    BigDecimal sumRevenueByMovieId(@Param("movieId") Long movieId);

    @Query("SELECT COALESCE(SUM(b.numberOfSeats), 0) FROM Booking b WHERE b.movieId = :movieId AND b.status = 'CONFIRMED'")
    Long sumSeatsBookedByMovieId(@Param("movieId") Long movieId);

    long countByTheaterId(Long theaterId);

    long countByMovieId(Long movieId);
}