package com.movie.theater_service.repository;
import com.movie.theater_service.entity.Showtime;
import com.movie.theater_service.entity.ShowtimeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    List<Showtime> findByMovieId(Long movieId);

    List<Showtime> findByTheaterId(Long theaterId);

    List<Showtime> findByTheaterIdAndMovieId(Long theaterId, Long movieId);

    List<Showtime> findByStatus(ShowtimeStatus status);

    @Query("SELECT s FROM Showtime s WHERE s.theaterId = :theaterId " +
            "AND s.screenNumber = :screenNumber " +
            "AND s.showDateTime BETWEEN :startTime AND :endTime")
    List<Showtime> findConflictingShowtimes(
            @Param("theaterId") Long theaterId,
            @Param("screenNumber") Integer screenNumber,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query("SELECT s FROM Showtime s WHERE s.movieId = :movieId " +
            "AND s.showDateTime >= :fromDate " +
            "ORDER BY s.showDateTime ASC")
    List<Showtime> findUpcomingShowtimesByMovie(
            @Param("movieId") Long movieId,
            @Param("fromDate") LocalDateTime fromDate
    );
}