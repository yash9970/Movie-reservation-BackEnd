package com.movie.booking_service.dto;

import java.math.BigDecimal;

/**
 * Theater/Movie booking statistics for the owner/admin dashboard.
 */
public record BookingStatsDto(
        Long entityId,               // theaterId or movieId
        String entityName,           // theater name or movie title
        long totalBookings,
        long confirmedBookings,
        long cancelledBookings,
        long totalSeatsBooked,
        BigDecimal totalRevenue,
        double occupancyPercentage
) {}
