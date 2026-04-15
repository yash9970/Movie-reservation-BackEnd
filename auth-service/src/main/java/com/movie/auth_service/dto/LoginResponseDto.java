package com.movie.auth_service.dto;
public record LoginResponseDto(
        String token,
        String tokenType,
        Long userId,
        String email,
        String role,
        Long expiresIn
) {
    public LoginResponseDto(String token, Long userId, String email, String role, Long expiresIn) {
        this(token, "Bearer", userId, email, role, expiresIn);
    }
}