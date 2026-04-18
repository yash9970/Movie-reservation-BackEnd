package com.movie.booking_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BookingRequestDto(

        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Showtime ID is required")
        Long showtimeId,

        @NotNull(message = "Number of seats is required")
        @Min(value = 1, message = "At least 1 seat must be booked")
        @Max(value = 10, message = "Maximum 10 seats can be booked at once")
        Integer numberOfSeats,

        String seatNumbers,

        // Optional: frontend-calculated total using per-category seat prices
        BigDecimal totalAmount,

        String specialRequests
) {}