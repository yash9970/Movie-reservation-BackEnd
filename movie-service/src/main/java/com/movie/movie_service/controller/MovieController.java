package com.movie.movie_service.controller;

import com.movie.movie_service.dto.MovieRequestDto;
import com.movie.movie_service.dto.MovieResponseDto;
import com.movie.movie_service.entity.Genre;
import com.movie.movie_service.entity.MovieStatus;
import com.movie.movie_service.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Tag(name = "Movie Management", description = "APIs for managing movies")
public class MovieController {

    private final MovieService movieService;

    // ─── Write operations (ADMIN only) ──────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create movie", description = "Admin only — creates a new movie.", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MovieResponseDto> createMovie(
            @Valid @RequestBody MovieRequestDto requestDto,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(requestDto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update movie", description = "Admin only — updates movie information.", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MovieResponseDto> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MovieRequestDto requestDto,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(movieService.updateMovie(id, requestDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete movie", description = "Admin only — soft-deletes a movie.", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteMovie(
            @PathVariable Long id,
            @RequestHeader("X-User-Role") String currentUserRole) {

        if (!"ADMIN".equals(currentUserRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }

    // ─── Read operations (public via gateway) ───────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID")
    public ResponseEntity<MovieResponseDto> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    @GetMapping
    @Operation(summary = "Get all movies")
    public ResponseEntity<List<MovieResponseDto>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @GetMapping("/now-showing")
    @Operation(summary = "Get now-showing movies", description = "Returns movies with status NOW_SHOWING")
    public ResponseEntity<List<MovieResponseDto>> getNowShowing() {
        return ResponseEntity.ok(movieService.getMoviesByStatus(MovieStatus.NOW_SHOWING));
    }

    @GetMapping("/coming-soon")
    @Operation(summary = "Get coming-soon movies", description = "Returns movies with status COMING_SOON")
    public ResponseEntity<List<MovieResponseDto>> getComingSoon() {
        return ResponseEntity.ok(movieService.getMoviesByStatus(MovieStatus.COMING_SOON));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get movies by status")
    public ResponseEntity<List<MovieResponseDto>> getMoviesByStatus(@PathVariable MovieStatus status) {
        return ResponseEntity.ok(movieService.getMoviesByStatus(status));
    }

    @GetMapping("/genre/{genre}")
    @Operation(summary = "Get movies by genre")
    public ResponseEntity<List<MovieResponseDto>> getMoviesByGenre(@PathVariable Genre genre) {
        return ResponseEntity.ok(movieService.getMoviesByGenre(genre));
    }

    @GetMapping("/search")
    @Operation(summary = "Search movies by title")
    public ResponseEntity<List<MovieResponseDto>> searchMoviesByTitle(@RequestParam String title) {
        return ResponseEntity.ok(movieService.searchMoviesByTitle(title));
    }

    @GetMapping("/language/{language}")
    @Operation(summary = "Get movies by language")
    public ResponseEntity<List<MovieResponseDto>> getMoviesByLanguage(@PathVariable String language) {
        return ResponseEntity.ok(movieService.getMoviesByLanguage(language));
    }
}