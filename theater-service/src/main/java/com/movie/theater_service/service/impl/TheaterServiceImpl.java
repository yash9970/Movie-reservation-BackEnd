package com.movie.theater_service.service.impl;

import com.movie.theater_service.dto.TheaterRequestDto;
import com.movie.theater_service.dto.TheaterResponseDto;
import com.movie.theater_service.entity.Theater;
import com.movie.theater_service.exception.TheaterNotFoundException;
import com.movie.theater_service.exception.UnauthorizedException;
import com.movie.theater_service.mapper.TheaterMapper;
import com.movie.theater_service.repository.TheaterRepository;
import com.movie.theater_service.service.TheaterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TheaterServiceImpl implements TheaterService {

    private final TheaterRepository theaterRepository;
    private final TheaterMapper theaterMapper;

    @Override
    public TheaterResponseDto createTheater(TheaterRequestDto requestDto, Long currentUserId, String currentUserRole) {
        log.info("Creating theater with name: {} by user: {}", requestDto.name(), currentUserId);

        Theater theater = theaterMapper.toEntity(requestDto);

        // ✅ Set owner and manager
        if ("ADMIN".equals(currentUserRole)) {
            // Admin can create theater for anyone
            theater.setOwnerId(requestDto.ownerId() != null ? requestDto.ownerId() : currentUserId);
            theater.setManagerId(requestDto.managerId());
        } else if ("THEATER_OWNER".equals(currentUserRole)) {
            // Theater owner can only create for themselves
            theater.setOwnerId(currentUserId);
            theater.setManagerId(requestDto.managerId());
        } else {
            throw new UnauthorizedException("Only ADMIN or THEATER_OWNER can create theaters");
        }

        Theater savedTheater = theaterRepository.save(theater);

        log.info("Theater created successfully with ID: {} for owner: {}",
                savedTheater.getId(), savedTheater.getOwnerId());
        return theaterMapper.toDto(savedTheater);
    }

    @Override
    @Transactional(readOnly = true)
    public TheaterResponseDto getTheaterById(Long id) {
        log.info("Fetching theater by ID: {}", id);

        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new TheaterNotFoundException("Theater not found with ID: " + id));

        return theaterMapper.toDto(theater);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheaterResponseDto> getAllTheaters() {
        log.info("Fetching all theaters");

        return theaterRepository.findAll().stream()
                .map(theaterMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheaterResponseDto> getTheatersByCity(String city) {
        log.info("Fetching theaters by city: {}", city);

        return theaterRepository.findByCity(city).stream()
                .map(theaterMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheaterResponseDto> getActiveTheaters() {
        log.info("Fetching active theaters");

        return theaterRepository.findByIsActive(true).stream()
                .map(theaterMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TheaterResponseDto> searchTheatersByName(String name) {
        log.info("Searching theaters by name: {}", name);

        return theaterRepository.findByNameContainingIgnoreCase(name).stream()
                .map(theaterMapper::toDto)
                .collect(Collectors.toList());
    }

    // ✅ NEW: Get theaters by owner
    @Override
    @Transactional(readOnly = true)
    public List<TheaterResponseDto> getTheatersByOwner(Long ownerId) {
        log.info("Fetching theaters for owner: {}", ownerId);

        return theaterRepository.findByOwnerId(ownerId).stream()
                .map(theaterMapper::toDto)
                .collect(Collectors.toList());
    }

    // ✅ NEW: Get my theaters
    @Override
    @Transactional(readOnly = true)
    public List<TheaterResponseDto> getMyTheaters(Long currentUserId) {
        log.info("Fetching theaters for current user (owner/manager): {}", currentUserId);

        return theaterRepository.findByOwnerIdOrManagerId(currentUserId, currentUserId).stream()
                .map(theaterMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public TheaterResponseDto updateTheater(Long id, TheaterRequestDto requestDto,
                                            Long currentUserId, String currentUserRole) {
        log.info("Updating theater with ID: {} by user: {}", id, currentUserId);

        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new TheaterNotFoundException("Theater not found with ID: " + id));

        // ✅ Authorization check
        if ("ADMIN".equals(currentUserRole)) {
            // Admin can update any theater
        } else if ("THEATER_OWNER".equals(currentUserRole)) {
            // Owner can only update their own theaters
            if (!theater.getOwnerId().equals(currentUserId)) {
                throw new UnauthorizedException("You can only update your own theaters");
            }
        } else if ("THEATER_MANAGER".equals(currentUserRole)) {
            // Manager can only update their assigned theater
            if (!currentUserId.equals(theater.getManagerId())) {
                throw new UnauthorizedException("You can only update your assigned theater");
            }
        } else {
            throw new UnauthorizedException("Only ADMIN, THEATER_OWNER or THEATER_MANAGER can update theaters");
        }

        theaterMapper.updateEntityFromDto(requestDto, theater);
        if ("ADMIN".equals(currentUserRole) || "THEATER_OWNER".equals(currentUserRole)) {
            if (requestDto.managerId() != null) {
                theater.setManagerId(requestDto.managerId());
            }
        }

        Theater updatedTheater = theaterRepository.save(theater);

        log.info("Theater updated successfully with ID: {}", updatedTheater.getId());
        return theaterMapper.toDto(updatedTheater);
    }

    @Override
    public void deleteTheater(Long id, Long currentUserId, String currentUserRole) {
        log.info("Deleting theater with ID: {} by user: {}", id, currentUserId);

        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new TheaterNotFoundException("Theater not found with ID: " + id));

        // ✅ Authorization check
        if ("ADMIN".equals(currentUserRole)) {
            // Admin can delete any theater
        } else if ("THEATER_OWNER".equals(currentUserRole)) {
            // Owner can only delete their own theaters
            if (!theater.getOwnerId().equals(currentUserId)) {
                throw new UnauthorizedException("You can only delete your own theaters");
            }
        } else {
            throw new UnauthorizedException("Only ADMIN or THEATER_OWNER can delete theaters");
        }

        theaterRepository.delete(theater);
        log.info("Theater deleted successfully with ID: {}", id);
    }

    @Override
    public TheaterResponseDto assignManager(Long id, Long managerId, Long currentUserId, String currentUserRole) {
        log.info("Assigning manager {} to theater {}", managerId, id);

        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new TheaterNotFoundException("Theater not found with ID: " + id));

        // Authorization check
        if (!"ADMIN".equals(currentUserRole)) {
            if (!("THEATER_OWNER".equals(currentUserRole) && theater.getOwnerId().equals(currentUserId))) {
                throw new UnauthorizedException("Only ADMIN or the THEATER_OWNER can assign a manager to this theater");
            }
        }

        // Ideally, we'd call userClient to verify the managerId exists and has THEATER_MANAGER role, 
        // but for now we'll just set it.
        theater.setManagerId(managerId);
        Theater updatedTheater = theaterRepository.save(theater);

        return theaterMapper.toDto(updatedTheater);
    }
}