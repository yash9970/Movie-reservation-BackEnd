package com.movie.booking_service.client;
import com.movie.booking_service.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "movie-service",configuration = FeignClientConfiguration.class)
public interface MovieClient {

    @GetMapping("/api/movies/{id}")
    Object getMovieById(@PathVariable Long id);
}