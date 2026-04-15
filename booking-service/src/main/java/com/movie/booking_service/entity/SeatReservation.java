package com.movie.booking_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Tracks individual seat occupancy per showtime.
 *
 * The unique constraint on (showtimeId, seatLabel) is enforced at the database
 * level — this means a duplicate seat booking will throw a DataIntegrityViolationException
 * BEFORE any race condition can succeed. This is the database-level guard.
 *
 * Combined with @Version on Booking and @Transactional on the service,
 * this gives three layers of protection against double-booking.
 */
@Entity
@Table(
        name = "seat_reservations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_showtime_seat",
                        columnNames = {"showtime_id", "seat_label"}
                )
        },
        indexes = {
                @Index(name = "idx_seat_showtime",  columnList = "showtime_id"),
                @Index(name = "idx_seat_booking",   columnList = "booking_id")
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The showtime this seat belongs to */
    @Column(name = "showtime_id", nullable = false)
    private Long showtimeId;

    /**
     * Human-readable seat label, e.g. "A1", "B10", "G7".
     * Format: [ROW_LETTER][SEAT_NUMBER]
     */
    @Column(name = "seat_label", nullable = false, length = 10)
    private String seatLabel;

    /**
     * The booking that reserved this seat.
     * Null means the seat is being held temporarily (future feature).
     */
    @Column(name = "booking_id")
    private Long bookingId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime reservedAt;
}
