package com.movie.theater_service.dto;


import com.movie.theater_service.entity.ShowtimeStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeResponseDto(
        Long id,
        Long movieId,
        Long theaterId,
        Integer screenNumber,
        LocalDateTime showDateTime,
        Integer totalSeats,
        Integer availableSeats,
        BigDecimal pricePerSeat,
        ShowtimeStatus status,
        String seatLayoutConfig,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}