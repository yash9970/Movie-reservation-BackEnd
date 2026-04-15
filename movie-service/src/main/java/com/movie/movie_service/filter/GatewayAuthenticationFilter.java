package com.movie.movie_service.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class GatewayAuthenticationFilter extends OncePerRequestFilter {

    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
            "/actuator",
            "/swagger-ui",
            "/v3/api-docs",
            "/api-docs"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        log.debug("Movie Service - Processing request: {} {}", method, path);

        // 1. Allow public endpoints (Swagger, Actuator)
        if (isPublicEndpoint(path)) {
            log.debug("Public endpoint accessed: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Check if request came through API Gateway (has gateway headers)
        String gatewayUserId = request.getHeader("X-User-Id");
        String gatewayUserRole = request.getHeader("X-User-Role");

        if (gatewayUserId != null && gatewayUserRole != null) {
            log.info("✅ Request authenticated via Gateway - User: {}, Role: {}, Path: {} {}",
                    gatewayUserId, gatewayUserRole, method, path);
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Block all other direct access attempts
        log.warn("❌ Direct access blocked - Path: {}, Method: {}, Remote: {}",
                path, method, request.getRemoteAddr());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"error\":\"Forbidden\",\"message\":\"Direct access not allowed. Please use API Gateway at http://localhost:8080\"}"
        );
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }
}