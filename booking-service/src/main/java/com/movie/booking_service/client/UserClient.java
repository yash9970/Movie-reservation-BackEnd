package com.movie.booking_service.client;
import com.movie.booking_service.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service",configuration = FeignClientConfiguration.class)
public interface UserClient {

    @GetMapping("/api/users/{id}")
    Object getUserById(@PathVariable Long id);
}