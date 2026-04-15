package com.movie.booking_service.dto;
import com.movie.booking_service.entity.BookingStatus;
import com.movie.booking_service.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponseDto(
        Long id,
        String bookingReference,
        Long userId,
        Long showtimeId,
        Long movieId,
        Long theaterId,
        Integer numberOfSeats,
        BigDecimal totalAmount,
        BookingStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime bookingDateTime,
        String seatNumbers,
        String specialRequests,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}