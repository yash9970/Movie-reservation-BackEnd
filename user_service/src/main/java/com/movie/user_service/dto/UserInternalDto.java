package com.movie.user_service.dto;

import com.movie.user_service.entity.UserRole;
import java.time.LocalDateTime;

// Internal DTO - includes password for Auth Service
public record UserInternalDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String password,
        String phoneNumber,
        UserRole role,
        Boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}