package com.movie.theater_service.client;
import com.movie.theater_service.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "movie-service",configuration = FeignClientConfiguration.class)
public interface MovieClient {

    @GetMapping("/api/movies/{id}")
    java.util.Map<String, Object> getMovieById(@PathVariable Long id);
}