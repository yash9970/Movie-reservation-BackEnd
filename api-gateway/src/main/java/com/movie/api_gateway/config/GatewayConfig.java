package com.movie.api_gateway.config;
import com.movie.api_gateway.filter.AuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private AuthenticationFilter authenticationFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth Service Routes
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri("lb://AUTH-SERVICE"))

                // User Service Routes (Protected)
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri("lb://USER-SERVICE"))

                // Movie Service Routes (GET public, POST/PUT/DELETE protected)
                .route("movie-service", r -> r
                        .path("/api/movies/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri("lb://MOVIE-SERVICE"))

                // Theater Service Routes (GET public, others protected)
                .route("theater-service", r -> r
                        .path("/api/theaters/**", "/api/showtimes/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri("lb://THEATER-SERVICE"))

                // Booking Service Routes (All protected)
                .route("booking-service", r -> r
                        .path("/api/bookings/**")
                        .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                        .uri("lb://BOOKING-SERVICE"))

                .build();
    }
}