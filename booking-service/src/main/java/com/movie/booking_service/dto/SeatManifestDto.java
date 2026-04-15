package com.movie.booking_service.dto;

public record SeatManifestDto(
    String seatLabel,
    String status, // RESERVED, LOCKED
    String bookingReference,
    Long userId,
    String userName,
    String userEmail
) {}
