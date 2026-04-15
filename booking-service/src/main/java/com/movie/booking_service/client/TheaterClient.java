package com.movie.booking_service.client;
import com.movie.booking_service.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "theater-service",configuration = FeignClientConfiguration.class)
public interface TheaterClient {

    @GetMapping("/api/showtimes/{id}")
    Map<String, Object> getShowtimeById(@PathVariable Long id);

    @PostMapping("/api/showtimes/{id}/reserve")
    Map<String, Object> reserveSeats(@PathVariable Long id, @RequestParam Integer numberOfSeats);

    @PatchMapping("/api/showtimes/{id}/release")
    Map<String, Object> releaseSeats(@PathVariable Long id, @RequestParam Integer numberOfSeats);
}