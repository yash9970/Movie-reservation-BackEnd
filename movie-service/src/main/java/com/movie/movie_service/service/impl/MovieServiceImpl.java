package com.movie.movie_service.service.impl;
import com.movie.movie_service.dto.MovieRequestDto;
import com.movie.movie_service.dto.MovieResponseDto;
import com.movie.movie_service.entity.Genre;
import com.movie.movie_service.entity.Movie;
import com.movie.movie_service.entity.MovieStatus;
import com.movie.movie_service.exception.MovieNotFoundException;
import com.movie.movie_service.mapper.MovieMapper;
import com.movie.movie_service.repository.MovieRepository;
import com.movie.movie_service.service.MovieService;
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
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieMapper movieMapper;

    @Override
    public MovieResponseDto createMovie(MovieRequestDto requestDto) {
        log.info("Creating movie with title: {}", requestDto.title());

        Movie movie = movieMapper.toEntity(requestDto);
        Movie savedMovie = movieRepository.save(movie);

        log.info("Movie created successfully with ID: {}", savedMovie.getId());
        return movieMapper.toDto(savedMovie);
    }

    @Override
    @Transactional(readOnly = true)
    public MovieResponseDto getMovieById(Long id) {
        log.info("Fetching movie by ID: {}", id);

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + id));

        return movieMapper.toDto(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponseDto> getAllMovies() {
        log.info("Fetching all movies");

        return movieRepository.findAll().stream()
                .map(movieMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponseDto> getMoviesByStatus(MovieStatus status) {
        log.info("Fetching movies by status: {}", status);

        return movieRepository.findByStatus(status).stream()
                .map(movieMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponseDto> getMoviesByGenre(Genre genre) {
        log.info("Fetching movies by genre: {}", genre);

        return movieRepository.findByGenre(genre).stream()
                .map(movieMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponseDto> searchMoviesByTitle(String title) {
        log.info("Searching movies by title: {}", title);

        return movieRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(movieMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponseDto> getMoviesByLanguage(String language) {
        log.info("Fetching movies by language: {}", language);

        return movieRepository.findByLanguage(language).stream()
                .map(movieMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public MovieResponseDto updateMovie(Long id, MovieRequestDto requestDto) {
        log.info("Updating movie with ID: {}", id);

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + id));

        movieMapper.updateEntityFromDto(requestDto, movie);
        Movie updatedMovie = movieRepository.save(movie);

        log.info("Movie updated successfully with ID: {}", updatedMovie.getId());
        return movieMapper.toDto(updatedMovie);
    }

    @Override
    public void deleteMovie(Long id) {
        log.info("Deleting movie with ID: {}", id);

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with ID: " + id));

        movieRepository.delete(movie);
        log.info("Movie deleted successfully with ID: {}", id);
    }
}