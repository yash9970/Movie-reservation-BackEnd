package com.movie.user_service.filter;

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
            "/v3/api-docs"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        log.debug("Processing request: {} {}", method, path);

        // 1. Allow public endpoints
        if (isPublicEndpoint(path)) {
            log.debug("Public endpoint accessed: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Check if request came through API Gateway (has gateway headers)
        String gatewayUserId = request.getHeader("X-User-Id");
        String gatewayUserRole = request.getHeader("X-User-Role");
        System.out.println(gatewayUserId);

        if (gatewayUserId != null && gatewayUserRole != null) {
            log.debug("Request authenticated via API Gateway - User: {}, Role: {}", gatewayUserId, gatewayUserRole);
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Check for internal service-to-service communication (Feign)
        if (isInternalServiceRequest(request, path, method)) {
            log.debug("Internal service-to-service communication allowed for: {} {}", method, path);
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Block all other direct access attempts
        log.warn("Direct access blocked - Path: {}, Method: {}, Remote: {}",
                path, method, request.getRemoteAddr());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        response.getWriter().write(
                "{\"error\":\"Forbidden\",\"message\":\"Direct access not allowed. Please use API Gateway.\"}"
        );
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private boolean isInternalServiceRequest(HttpServletRequest request, String path, String method) {
        // Check for Feign User-Agent
        String userAgent = request.getHeader("User-Agent");
        boolean isFeignClient = userAgent != null &&
                (userAgent.contains("Java") ||
                        userAgent.contains("Feign") ||
                        userAgent.contains("Apache-HttpClient"));

        // Allow internal calls to specific endpoints
        boolean isInternalEndpoint =
                (path.equals("/api/users") && method.equals("POST")) ||  // User creation
                        (path.startsWith("/api/users/internal/") && method.equals("GET"));  // Email lookup

        return isFeignClient && isInternalEndpoint;
    }
}