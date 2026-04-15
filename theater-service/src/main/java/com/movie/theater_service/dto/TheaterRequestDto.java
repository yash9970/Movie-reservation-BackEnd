package com.movie.theater_service.dto;
import jakarta.validation.constraints.*;

public record TheaterRequestDto(

        @NotBlank(message = "Theater name is required")
        String name,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "State is required")
        String state,

        @NotBlank(message = "Zip code is required")
        @Pattern(regexp = "^[0-9]{5,6}$", message = "Zip code must be 5 or 6 digits")
        String zipCode,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
        String phoneNumber,

        @NotNull(message = "Total screens is required")
        @Min(value = 1, message = "Theater must have at least 1 screen")
        Integer totalScreens,
        Long ownerId,
        Long managerId,
        Double defaultBasePrice,
        String defaultSeatLayoutConfig,
        String concessionsConfig
) {}