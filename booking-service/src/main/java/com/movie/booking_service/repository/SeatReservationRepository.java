package com.movie.booking_service.repository;

import com.movie.booking_service.entity.SeatReservation;
import com.movie.booking_service.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatReservationRepository extends JpaRepository<SeatReservation, Long> {

    List<SeatReservation> findByShowtimeId(Long showtimeId);

    List<SeatReservation> findByShowtimeIdAndStatus(Long showtimeId, SeatStatus status);

    List<SeatReservation> findByBookingId(Long bookingId);

    Optional<SeatReservation> findByShowtimeIdAndSeatLabel(Long showtimeId, String seatLabel);

    /** Check if a specific seat is reserved for a showtime */
    boolean existsByShowtimeIdAndSeatLabelAndStatus(Long showtimeId, String seatLabel, SeatStatus status);

    /** Get all reserved seat labels for a showtime — used to render the seat map */
    @Query("SELECT sr.seatLabel FROM SeatReservation sr WHERE sr.showtimeId = :showtimeId AND sr.status = :status")
    List<String> findReservedSeatLabels(@Param("showtimeId") Long showtimeId, @Param("status") SeatStatus status);

    /** Count reserved seats for a showtime */
    long countByShowtimeIdAndStatus(Long showtimeId, SeatStatus status);
}
