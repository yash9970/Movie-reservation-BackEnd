package com.movie.theater_service.controller;

import com.movie.theater_service.dto.ShowtimeRequestDto;
import com.movie.theater_service.dto.ShowtimeResponseDto;
import com.movie.theater_service.service.ShowtimeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
@RequiredArgsConstructor
@Tag(name = "Showtime Management", description = "APIs for managing movie showtimes")
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    @PostMapping
    @Operation(summary = "Create a new showtime", description = "Creates a new showtime for a movie at a theater")
    public ResponseEntity<ShowtimeResponseDto> createShowtime(@Valid @RequestBody ShowtimeRequestDto requestDto,
                                                              @RequestHeader("X-User-Id") Long currentUserId,
                                                              @RequestHeader("X-User-Role") String currentUserRole) {
        ShowtimeResponseDto response = showtimeService.createShowtime(requestDto,currentUserId,currentUserRole);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get showtime by ID", description = "Retrieves a showtime by its unique identifier")
    public ResponseEntity<ShowtimeResponseDto> getShowtimeById(@PathVariable Long id) {
        ShowtimeResponseDto response = showtimeService.getShowtimeById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all showtimes", description = "Retrieves all showtimes in the system")
    public ResponseEntity<List<ShowtimeResponseDto>> getAllShowtimes() {
        List<ShowtimeResponseDto> response = showtimeService.getAllShowtimes();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get showtimes by movie", description = "Retrieves all showtimes for a specific movie")
    public ResponseEntity<List<ShowtimeResponseDto>> getShowtimesByMovie(@PathVariable Long movieId) {
        List<ShowtimeResponseDto> response = showtimeService.getShowtimesByMovie(movieId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/theater/{theaterId}")
    @Operation(summary = "Get showtimes by theater", description = "Retrieves all showtimes for a specific theater")
    public ResponseEntity<List<ShowtimeResponseDto>> getShowtimesByTheater(@PathVariable Long theaterId) {
        List<ShowtimeResponseDto> response = showtimeService.getShowtimesByTheater(theaterId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/theater/{theaterId}/movie/{movieId}")
    @Operation(summary = "Get showtimes by theater and movie", description = "Retrieves showtimes for a specific movie at a specific theater")
    public ResponseEntity<List<ShowtimeResponseDto>> getShowtimesByTheaterAndMovie(
            @PathVariable Long theaterId,
            @PathVariable Long movieId) {
        List<ShowtimeResponseDto> response = showtimeService.getShowtimesByTheaterAndMovie(theaterId, movieId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movie/{movieId}/upcoming")
    @Operation(summary = "Get upcoming showtimes by movie", description = "Retrieves upcoming showtimes for a specific movie")
    public ResponseEntity<List<ShowtimeResponseDto>> getUpcomingShowtimesByMovie(@PathVariable Long movieId) {
        List<ShowtimeResponseDto> response = showtimeService.getUpcomingShowtimesByMovie(movieId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update showtime", description = "Updates an existing showtime's information")
    public ResponseEntity<ShowtimeResponseDto> updateShowtime(
            @PathVariable Long id,
            @Valid @RequestBody ShowtimeRequestDto requestDto,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {
        ShowtimeResponseDto response = showtimeService.updateShowtime(id, requestDto, currentUserId, currentUserRole);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete showtime", description = "Deletes a showtime from the system")
    public ResponseEntity<Void> deleteShowtime(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {
        showtimeService.deleteShowtime(id, currentUserId, currentUserRole);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reserve")
    @Operation(summary = "Reserve seats", description = "Reserves seats for a specific showtime")
    public ResponseEntity<ShowtimeResponseDto> reserveSeats(
            @PathVariable Long id,
            @RequestParam Integer numberOfSeats) {
        ShowtimeResponseDto response = showtimeService.reserveSeats(id, numberOfSeats);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/release")
    @Operation(summary = "Release seats", description = "Releases reserved seats for a specific showtime")
    public ResponseEntity<ShowtimeResponseDto> releaseSeats(
            @PathVariable Long id,
            @RequestParam Integer numberOfSeats) {
        ShowtimeResponseDto response = showtimeService.releaseSeats(id, numberOfSeats);
        return ResponseEntity.ok(response);
    }
}