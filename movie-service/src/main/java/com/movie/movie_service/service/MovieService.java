package com.movie.movie_service.service;
import com.movie.movie_service.dto.MovieRequestDto;
import com.movie.movie_service.dto.MovieResponseDto;
import com.movie.movie_service.entity.Genre;
import com.movie.movie_service.entity.MovieStatus;

import java.util.List;

public interface MovieService {

    MovieResponseDto createMovie(MovieRequestDto requestDto);

    MovieResponseDto getMovieById(Long id);

    List<MovieResponseDto> getAllMovies();

    List<MovieResponseDto> getMoviesByStatus(MovieStatus status);

    List<MovieResponseDto> getMoviesByGenre(Genre genre);

    List<MovieResponseDto> searchMoviesByTitle(String title);

    List<MovieResponseDto> getMoviesByLanguage(String language);

    MovieResponseDto updateMovie(Long id, MovieRequestDto requestDto);

    void deleteMovie(Long id);
}