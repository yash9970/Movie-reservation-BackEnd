package com.movie.theater_service.filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class GatewayAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Allow actuator and swagger endpoints
        if (path.startsWith("/actuator") || path.startsWith("/swagger-ui") || path.startsWith("/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check for gateway headers
        String userId = request.getHeader("X-User-Id");
        String userRole = request.getHeader("X-User-Role");

        // If headers are present, request came through gateway
        if (userId != null && userRole != null) {
            log.debug("Request authenticated via gateway for user: {} with role: {}", userId, userRole);
            filterChain.doFilter(request, response);
        } else {
            // Direct access attempt without going through gateway
            log.warn("Direct access attempt blocked for path: {}", path);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\":\"Direct access not allowed. Please use API Gateway.\"}");
        }
    }
}