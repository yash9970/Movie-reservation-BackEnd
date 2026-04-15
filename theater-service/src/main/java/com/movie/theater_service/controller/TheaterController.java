package com.movie.theater_service.controller;

import com.movie.theater_service.dto.TheaterRequestDto;
import com.movie.theater_service.dto.TheaterResponseDto;
import com.movie.theater_service.service.TheaterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theaters")
@RequiredArgsConstructor
@Tag(name = "Theater Management", description = "APIs for managing theaters")
public class TheaterController {

    private final TheaterService theaterService;

    @PostMapping
    @Operation(summary = "Create a new theater", description = "Creates a new theater in the system")
    public ResponseEntity<TheaterResponseDto> createTheater(
            @Valid @RequestBody TheaterRequestDto requestDto,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        TheaterResponseDto response = theaterService.createTheater(requestDto, currentUserId, currentUserRole);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get theater by ID", description = "Retrieves a theater by its unique identifier")
    public ResponseEntity<TheaterResponseDto> getTheaterById(@PathVariable Long id) {
        TheaterResponseDto response = theaterService.getTheaterById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all theaters", description = "Retrieves all theaters in the system")
    public ResponseEntity<List<TheaterResponseDto>> getAllTheaters() {
        List<TheaterResponseDto> response = theaterService.getAllTheaters();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/city/{city}")
    @Operation(summary = "Get theaters by city", description = "Retrieves theaters filtered by city")
    public ResponseEntity<List<TheaterResponseDto>> getTheatersByCity(@PathVariable String city) {
        List<TheaterResponseDto> response = theaterService.getTheatersByCity(city);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Get active theaters", description = "Retrieves all active theaters")
    public ResponseEntity<List<TheaterResponseDto>> getActiveTheaters() {
        List<TheaterResponseDto> response = theaterService.getActiveTheaters();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search theaters by name", description = "Searches for theaters containing the specified name")
    public ResponseEntity<List<TheaterResponseDto>> searchTheatersByName(@RequestParam String name) {
        List<TheaterResponseDto> response = theaterService.searchTheatersByName(name);
        return ResponseEntity.ok(response);
    }

    // ✅ NEW: Get my theaters
    @GetMapping("/my-theaters")
    @Operation(summary = "Get my theaters", description = "Get theaters owned by current user")
    public ResponseEntity<List<TheaterResponseDto>> getMyTheaters(
            @RequestHeader("X-User-Id") Long currentUserId) {

        List<TheaterResponseDto> response = theaterService.getMyTheaters(currentUserId);
        return ResponseEntity.ok(response);
    }

    // ✅ NEW: Get theaters by owner (Admin only)
    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Get theaters by owner", description = "Get all theaters for a specific owner (Admin only)")
    public ResponseEntity<List<TheaterResponseDto>> getTheatersByOwner(
            @PathVariable Long ownerId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<TheaterResponseDto> response = theaterService.getTheatersByOwner(ownerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update theater", description = "Updates an existing theater's information")
    public ResponseEntity<TheaterResponseDto> updateTheater(
            @PathVariable Long id,
            @Valid @RequestBody TheaterRequestDto requestDto,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        TheaterResponseDto response = theaterService.updateTheater(id, requestDto, currentUserId, currentUserRole);
        return ResponseEntity.ok(response);
    }

    // ✅ NEW: Assign manager
    @PatchMapping("/{id}/assign-manager")
    @Operation(summary = "Assign a manager", description = "Assigns a THEATER_MANAGER to a theater (Admin/Owner only)")
    public ResponseEntity<TheaterResponseDto> assignManager(
            @PathVariable Long id,
            @RequestParam Long managerId,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        TheaterResponseDto response = theaterService.assignManager(id, managerId, currentUserId, currentUserRole);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete theater", description = "Deletes a theater from the system")
    public ResponseEntity<Void> deleteTheater(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestHeader("X-User-Role") String currentUserRole) {

        theaterService.deleteTheater(id, currentUserId, currentUserRole);
        return ResponseEntity.noContent().build();
    }
}