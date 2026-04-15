package com.movie.theater_service.dto;

import com.movie.theater_service.entity.ShowtimeStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeRequestDto(

        @NotNull(message = "Movie ID is required")
        Long movieId,

        @NotNull(message = "Theater ID is required")
        Long theaterId,

        @NotNull(message = "Screen number is required")
        @Min(value = 1, message = "Screen number must be at least 1")
        Integer screenNumber,

        @NotNull(message = "Show date and time is required")
        @Future(message = "Show date and time must be in the future")
        LocalDateTime showDateTime,

        @NotNull(message = "Total seats is required")
        @Min(value = 1, message = "Total seats must be at least 1")
        Integer totalSeats,

        @NotNull(message = "Price per seat is required")
        @DecimalMin(value = "0.0", message = "Price must be positive")
        BigDecimal pricePerSeat,

        @NotNull(message = "Status is required")
        ShowtimeStatus status,
        
        String seatLayoutConfig
) {}