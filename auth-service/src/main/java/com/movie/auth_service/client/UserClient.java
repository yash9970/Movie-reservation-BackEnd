package com.movie.auth_service.client;
import com.movie.auth_service.config.FeignClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "user-service",configuration = FeignClientConfiguration.class)
public interface UserClient {

    @GetMapping("/api/users/internal/email/{email}")  // ✅ Use internal endpoint
    Map<String, Object> getUserByEmail(@PathVariable String email);

    @PostMapping("/api/users")
    Map<String, Object> createUser(@RequestBody Map<String, Object> userRequest);

}