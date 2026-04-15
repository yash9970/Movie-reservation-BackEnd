package com.movie.theater_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "showtimes", indexes = {
        @Index(name = "idx_showtime_movie",           columnList = "movieId"),
        @Index(name = "idx_showtime_theater",         columnList = "theaterId"),
        @Index(name = "idx_showtime_theater_screen",  columnList = "theaterId, screenNumber"),
        @Index(name = "idx_showtime_datetime",        columnList = "showDateTime")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Showtime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long movieId;

    @Column(nullable = false)
    private Long theaterId;

    @Column(nullable = false)
    private Integer screenNumber;

    @Column(nullable = false)
    private LocalDateTime showDateTime;

    /** Duration from movie-service — used for accurate conflict detection */
    @Column(nullable = false)
    private Integer durationMinutes;

    @Column(nullable = false)
    private Integer totalSeats;

    @Column(nullable = false)
    private Integer availableSeats;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerSeat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShowtimeStatus status;

    @Column(columnDefinition = "TEXT")
    private String seatLayoutConfig;

    /**
     * Optimistic locking — prevents concurrent updates from corrupting seat counts.
     * JPA auto-increments this on every update and throws OptimisticLockException
     * if two transactions try to update the same row simultaneously.
     */
    @Version
    private Long version;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
