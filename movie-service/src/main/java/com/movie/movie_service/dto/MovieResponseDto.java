package com.movie.movie_service.dto;
import com.movie.movie_service.entity.Genre;
import com.movie.movie_service.entity.MovieStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MovieResponseDto(
        Long id,
        String title,
        String description,
        String director,
        String language,
        Genre genre,
        Integer durationMinutes,
        LocalDate releaseDate,
        BigDecimal rating,
        String cast,
        String posterUrl,
        String trailerUrl,
        MovieStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}