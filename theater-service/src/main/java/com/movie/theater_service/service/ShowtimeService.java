package com.movie.theater_service.service;

import com.movie.theater_service.dto.ShowtimeRequestDto;
import com.movie.theater_service.dto.ShowtimeResponseDto;

import java.util.List;

public interface ShowtimeService {

    ShowtimeResponseDto createShowtime(ShowtimeRequestDto requestDto, Long currentUserId, String currentUserRole);

    ShowtimeResponseDto getShowtimeById(Long id);

    List<ShowtimeResponseDto> getAllShowtimes();

    List<ShowtimeResponseDto> getShowtimesByMovie(Long movieId);

    List<ShowtimeResponseDto> getShowtimesByTheater(Long theaterId);

    List<ShowtimeResponseDto> getShowtimesByTheaterAndMovie(Long theaterId, Long movieId);

    List<ShowtimeResponseDto> getUpcomingShowtimesByMovie(Long movieId);

    ShowtimeResponseDto updateShowtime(Long id, ShowtimeRequestDto requestDto, Long currentUserId, String currentUserRole);

    void deleteShowtime(Long id, Long currentUserId, String currentUserRole);

    ShowtimeResponseDto reserveSeats(Long showtimeId, Integer numberOfSeats);

    ShowtimeResponseDto releaseSeats(Long showtimeId, Integer numberOfSeats);
}