package com.movie.theater_service.service.impl;
import com.movie.theater_service.client.MovieClient;
import com.movie.theater_service.dto.ShowtimeRequestDto;
import com.movie.theater_service.dto.ShowtimeResponseDto;
import com.movie.theater_service.entity.Showtime;
import com.movie.theater_service.entity.Theater;
import com.movie.theater_service.exception.ShowtimeConflictException;
import com.movie.theater_service.exception.ShowtimeNotFoundException;
import com.movie.theater_service.exception.TheaterNotFoundException;
import com.movie.theater_service.exception.UnauthorizedException;
import com.movie.theater_service.mapper.ShowtimeMapper;
import com.movie.theater_service.repository.ShowtimeRepository;
import com.movie.theater_service.repository.TheaterRepository;
import com.movie.theater_service.service.ShowtimeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShowtimeServiceImpl implements ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final TheaterRepository theaterRepository;
    private final ShowtimeMapper showtimeMapper;
    private final MovieClient movieClient;

    @Override
    public ShowtimeResponseDto createShowtime(ShowtimeRequestDto requestDto, Long currentUserId, String currentUserRole) {
        log.info("Creating showtime for movie ID: {} at theater ID: {}",
                requestDto.movieId(), requestDto.theaterId());
               // Verify theater exists
        Theater theater = theaterRepository.findById(requestDto.theaterId())
                .orElseThrow(() -> new TheaterNotFoundException(
                        "Theater not found with ID: " + requestDto.theaterId()));
        if ("THEATER_OWNER".equals(currentUserRole)) {
            if (!theater.getOwnerId().equals(currentUserId)) {
                throw new UnauthorizedException("You can only create showtimes for your own theaters");
            }
        } else if ("THEATER_MANAGER".equals(currentUserRole)) {
            if (theater.getManagerId() == null || !theater.getManagerId().equals(currentUserId)) {
                throw new UnauthorizedException("You are not assigned as the manager for this theater");
            }
        } else if (!"ADMIN".equals(currentUserRole)) {
             throw new UnauthorizedException("You are not authorized to create showtimes");
        }
        // Verify screen number is valid
        if (requestDto.screenNumber() > theater.getTotalScreens()) {
            throw new ShowtimeConflictException(
                    "Screen number exceeds total screens in theater");
        }

        // Verify movie exists (via Feign client) and extract duration
        java.util.Map<String, Object> movieData;
        try {
            movieData = movieClient.getMovieById(requestDto.movieId());
        } catch (Exception e) {
            throw new ShowtimeConflictException("Movie not found with ID: " + requestDto.movieId());
        }

        Integer durationMinutes = (Integer) movieData.getOrDefault("durationMinutes", 120);

        // Check for conflicts (movie duration + 30 minutes for cleaning)
        LocalDateTime endTime = requestDto.showDateTime().plusMinutes(durationMinutes + 30);
        List<Showtime> conflicts = showtimeRepository.findConflictingShowtimes(
                requestDto.theaterId(),
                requestDto.screenNumber(),
                requestDto.showDateTime(),
                endTime
        );

        if (!conflicts.isEmpty()) {
            throw new ShowtimeConflictException(
                    "Showtime conflicts with existing showtime on the same screen");
        }

        Showtime showtime = showtimeMapper.toEntity(requestDto);
        showtime.setDurationMinutes(durationMinutes);
        Showtime savedShowtime = showtimeRepository.save(showtime);

        log.info("Showtime created successfully with ID: {}", savedShowtime.getId());
        return showtimeMapper.toDto(savedShowtime);
    }

    @Override
    @Transactional(readOnly = true)
    public ShowtimeResponseDto getShowtimeById(Long id) {
        log.info("Fetching showtime by ID: {}", id);

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found with ID: " + id));

        return showtimeMapper.toDto(showtime);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeResponseDto> getAllShowtimes() {
        log.info("Fetching all showtimes");

        return showtimeRepository.findAll().stream()
                .map(showtimeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeResponseDto> getShowtimesByMovie(Long movieId) {
        log.info("Fetching showtimes for movie ID: {}", movieId);

        return showtimeRepository.findByMovieId(movieId).stream()
                .map(showtimeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeResponseDto> getShowtimesByTheater(Long theaterId) {
        log.info("Fetching showtimes for theater ID: {}", theaterId);

        return showtimeRepository.findByTheaterId(theaterId).stream()
                .map(showtimeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeResponseDto> getShowtimesByTheaterAndMovie(Long theaterId, Long movieId) {
        log.info("Fetching showtimes for theater ID: {} and movie ID: {}", theaterId, movieId);
        return showtimeRepository.findByTheaterIdAndMovieId(theaterId, movieId).stream()
                .map(showtimeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeResponseDto> getUpcomingShowtimesByMovie(Long movieId) {
        log.info("Fetching upcoming showtimes for movie ID: {}", movieId);

        // Allow showtimes to be visible up to 10 minutes after they start
        return showtimeRepository.findUpcomingShowtimesByMovie(movieId, LocalDateTime.now().minusMinutes(10)).stream()
                .map(showtimeMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ShowtimeResponseDto updateShowtime(Long id, ShowtimeRequestDto requestDto, Long currentUserId, String currentUserRole) {
        log.info("Updating showtime with ID: {}", id);

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found with ID: " + id));
                
        // Fetch theater for auth check
        Theater theater = theaterRepository.findById(showtime.getTheaterId())
                .orElseThrow(() -> new TheaterNotFoundException("Theater not found"));
                
        if ("THEATER_OWNER".equals(currentUserRole)) {
            if (!theater.getOwnerId().equals(currentUserId)) {
                throw new UnauthorizedException("You can only update showtimes for your own theaters");
            }
        } else if ("THEATER_MANAGER".equals(currentUserRole)) {
            if (theater.getManagerId() == null || !theater.getManagerId().equals(currentUserId)) {
                throw new UnauthorizedException("You are not assigned as the manager for this theater");
            }
        } else if (!"ADMIN".equals(currentUserRole)) {
             throw new UnauthorizedException("You are not authorized to update showtimes");
        }

        if (showtime.getShowDateTime().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Cannot update a showtime that has already occurred");
        }

        if (showtime.getAvailableSeats() < showtime.getTotalSeats()) {
            throw new UnauthorizedException("Cannot update a showtime that has booked seats");
        }

        showtimeMapper.updateEntityFromDto(requestDto, showtime);
        Showtime updatedShowtime = showtimeRepository.save(showtime);

        log.info("Showtime updated successfully with ID: {}", updatedShowtime.getId());
        return showtimeMapper.toDto(updatedShowtime);
    }

    @Override
    public void deleteShowtime(Long id, Long currentUserId, String currentUserRole) {
        log.info("Deleting showtime with ID: {}", id);

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found with ID: " + id));

        Theater theater = theaterRepository.findById(showtime.getTheaterId())
                .orElseThrow(() -> new TheaterNotFoundException("Theater not found"));
                
        if ("THEATER_OWNER".equals(currentUserRole)) {
            if (!theater.getOwnerId().equals(currentUserId)) {
                throw new UnauthorizedException("You can only delete showtimes for your own theaters");
            }
        } else if ("THEATER_MANAGER".equals(currentUserRole)) {
            if (theater.getManagerId() == null || !theater.getManagerId().equals(currentUserId)) {
                throw new UnauthorizedException("You are not assigned as the manager for this theater");
            }
        } else if (!"ADMIN".equals(currentUserRole)) {
             throw new UnauthorizedException("You are not authorized to delete showtimes");
        }

        if (showtime.getShowDateTime().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Cannot delete a showtime that has already occurred");
        }

        if (showtime.getAvailableSeats() < showtime.getTotalSeats()) {
            throw new UnauthorizedException("Cannot delete a showtime that has booked seats");
        }

        showtimeRepository.delete(showtime);
        log.info("Showtime deleted successfully with ID: {}", id);
    }

    @Override
    public ShowtimeResponseDto reserveSeats(Long showtimeId, Integer numberOfSeats) {
        log.info("Reserving {} seats for showtime ID: {}", numberOfSeats, showtimeId);

        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found with ID: " + showtimeId));

        if (showtime.getAvailableSeats() < numberOfSeats) {
            throw new ShowtimeConflictException("Not enough seats available");
        }

        showtime.setAvailableSeats(showtime.getAvailableSeats() - numberOfSeats);
        Showtime updatedShowtime = showtimeRepository.save(showtime);

        log.info("Reserved {} seats successfully", numberOfSeats);
        return showtimeMapper.toDto(updatedShowtime);
    }

    @Override
    public ShowtimeResponseDto releaseSeats(Long showtimeId, Integer numberOfSeats) {
        log.info("Releasing {} seats for showtime ID: {}", numberOfSeats, showtimeId);

        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ShowtimeNotFoundException("Showtime not found with ID: " + showtimeId));

        int newAvailableSeats = showtime.getAvailableSeats() + numberOfSeats;
        if (newAvailableSeats > showtime.getTotalSeats()) {
            newAvailableSeats = showtime.getTotalSeats();
        }

        showtime.setAvailableSeats(newAvailableSeats);
        Showtime updatedShowtime = showtimeRepository.save(showtime);

        log.info("Released {} seats successfully", numberOfSeats);
        return showtimeMapper.toDto(updatedShowtime);
    }
}