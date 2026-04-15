package com.movie.movie_service.dto;
import com.movie.movie_service.entity.Genre;
import com.movie.movie_service.entity.MovieStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovieRequestDto(

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @NotBlank(message = "Director is required")
        String director,

        @NotBlank(message = "Language is required")
        String language,

        @NotNull(message = "Genre is required")
        Genre genre,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1 minute")
        Integer durationMinutes,

        @NotNull(message = "Release date is required")
        LocalDate releaseDate,

        @DecimalMin(value = "0.0", message = "Rating must be at least 0.0")
        @DecimalMax(value = "10.0", message = "Rating must not exceed 10.0")
        BigDecimal rating,

        @NotBlank(message = "Cast is required")
        String cast,

        String posterUrl,

        String trailerUrl,

        @NotNull(message = "Status is required")
        MovieStatus status
) {}