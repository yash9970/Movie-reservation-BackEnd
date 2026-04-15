package com.movie.movie_service.repository;
import com.movie.movie_service.entity.Genre;
import com.movie.movie_service.entity.Movie;
import com.movie.movie_service.entity.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByStatus(MovieStatus status);

    List<Movie> findByGenre(Genre genre);

    List<Movie> findByTitleContainingIgnoreCase(String title);

    List<Movie> findByLanguage(String language);
}