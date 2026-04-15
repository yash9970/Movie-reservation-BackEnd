package com.movie.theater_service.dto;
import java.time.LocalDateTime;

public record TheaterResponseDto(
        Long id,
        String name,
        String address,
        String city,
        String state,
        String zipCode,
        String phoneNumber,
        Integer totalScreens,
        Long ownerId,
        Long managerId,
        Boolean isActive,
        Double defaultBasePrice,
        String defaultSeatLayoutConfig,
        String concessionsConfig,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}