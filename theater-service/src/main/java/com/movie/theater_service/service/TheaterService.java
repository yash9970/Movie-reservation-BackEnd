package com.movie.theater_service.service;

import com.movie.theater_service.dto.TheaterRequestDto;
import com.movie.theater_service.dto.TheaterResponseDto;

import java.util.List;

public interface TheaterService {

    TheaterResponseDto createTheater(TheaterRequestDto requestDto, Long currentUserId, String currentUserRole);

    TheaterResponseDto getTheaterById(Long id);

    List<TheaterResponseDto> getAllTheaters();

    List<TheaterResponseDto> getTheatersByCity(String city);

    List<TheaterResponseDto> getActiveTheaters();

    List<TheaterResponseDto> searchTheatersByName(String name);

    // ✅ NEW: Get theaters by owner
    List<TheaterResponseDto> getTheatersByOwner(Long ownerId);

    // ✅ NEW: Get my theaters (current user)
    List<TheaterResponseDto> getMyTheaters(Long currentUserId);

    TheaterResponseDto updateTheater(Long id, TheaterRequestDto requestDto, Long currentUserId, String currentUserRole);

    TheaterResponseDto assignManager(Long id, Long managerId, Long currentUserId, String currentUserRole);

    void deleteTheater(Long id, Long currentUserId, String currentUserRole);
}