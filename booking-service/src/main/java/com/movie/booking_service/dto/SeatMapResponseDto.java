package com.movie.booking_service.dto;

import java.util.List;

/**
 * Response DTO for the seat map API.
 * Used by the frontend to render which seats are available vs. reserved.
 */
public record SeatMapResponseDto(
        Long showtimeId,
        Integer totalSeats,
        Integer availableSeats,
        Integer reservedSeats,
        List<String> reservedSeatLabels,
        List<String> availableSeatLabels
) {}
