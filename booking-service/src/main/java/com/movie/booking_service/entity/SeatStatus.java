package com.movie.booking_service.entity;

/**
 * Status of an individual seat within a showtime.
 * - RESERVED  : Seat is held as part of a booking (PENDING or CONFIRMED)
 * - RELEASED  : Seat was released due to cancellation
 */
public enum SeatStatus {
    RESERVED,
    RELEASED
}
