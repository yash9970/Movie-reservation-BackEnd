package com.movie.theater_service.repository;
import com.movie.theater_service.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, Long> {

    List<Theater> findByCity(String city);

    List<Theater> findByIsActive(Boolean isActive);

    List<Theater> findByNameContainingIgnoreCase(String name);
    List<Theater> findByOwnerId(Long ownerId);
    
    // Support manager discovery
    List<Theater> findByOwnerIdOrManagerId(Long ownerId, Long managerId);

    // ✅ NEW: Check if user owns theater
    Optional<Theater> findByIdAndOwnerId(Long id, Long ownerId);
}