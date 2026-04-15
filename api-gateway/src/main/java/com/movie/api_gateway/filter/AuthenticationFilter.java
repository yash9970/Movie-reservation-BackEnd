package com.movie.api_gateway.filter;

import com.movie.api_gateway.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            String method = request.getMethod().toString();

            log.debug("Processing request: {} {}", method, path);

            // =========================================================
            // 0. ALLOW CORS PREFLIGHT
            // =========================================================
            if ("OPTIONS".equalsIgnoreCase(method)) {
                return chain.filter(exchange);
            }

            // =========================================================
            // 1. AUTH SERVICE (PUBLIC)
            // =========================================================
            if (
                    path.equals("/api/auth/login") ||
                            path.equals("/api/auth/register")
            ) {
                System.out.print("here we are");
                return chain.filter(exchange);
            }

            // =========================================================
            // 2. USER SERVICE INTERNAL / REGISTRATION
            // =========================================================

            if (path.equals("/api/users") && method.equals("POST")) {
                System.out.print("here");
                return chain.filter(exchange);
            }

            if (path.startsWith("/api/users/internal/") && method.equals("GET")) {
                return chain.filter(exchange);
            }

            // =========================================================
            // 3. PUBLIC GET ENDPOINTS (BUT STILL VIA GATEWAY)
            // =========================================================
            List<String> publicGetEndpoints = List.of(
                    "/api/movies",
                    "/api/theaters",
                    "/api/showtimes"
            );

            // ✅ EXCEPTION: These specific GET endpoints REQUIRE authentication 
            // even if they start with a public prefix.
            List<String> protectedGetEndpoints = List.of(
                    "/api/theaters/my-theaters",
                    "/api/theaters/owner",
                    "/api/users/profile"
            );

            boolean isPublicGetEndpoint =
                    method.equals("GET") &&
                            publicGetEndpoints.stream().anyMatch(path::startsWith) &&
                            protectedGetEndpoints.stream().noneMatch(path::startsWith);

            if (isPublicGetEndpoint) {


                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-User-Id", "anonymous")
                        .header("X-User-Role", "PUBLIC")
                        .build();

                log.info("🌍 Public GET via Gateway: {}", path);

                return chain.filter(exchange.mutate().request(modifiedRequest).build());
            }

            // =========================================================
            // 4. EUREKA
            // =========================================================
            if (path.startsWith("/eureka")) {
                return chain.filter(exchange);
            }

            // =========================================================
            // 5. PROTECTED ENDPOINTS → JWT REQUIRED
            // =========================================================
            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange,
                        "Missing or invalid Authorization header",
                        HttpStatus.UNAUTHORIZED);
            }

            String token = authHeader.substring(7);

            try {
                if (jwtUtil.validateToken(token) == null) {
                    return onError(exchange,
                            "Invalid or expired token",
                            HttpStatus.UNAUTHORIZED);
                }

                String userId = jwtUtil.getUserIdFromToken(token);
                String role = jwtUtil.getRoleFromToken(token);

                ServerHttpRequest modifiedRequest = request.mutate()
                        .header("X-User-Id", userId)
                        .header("X-User-Role", role)
                        .build();

                log.info("✅ Authenticated via Gateway - User: {}, Role: {}", userId, role);

                return chain.filter(exchange.mutate().request(modifiedRequest).build());

            } catch (Exception e) {
                return onError(exchange,
                        "Token validation failed",
                        HttpStatus.UNAUTHORIZED);
            }
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String error, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");

        String body = String.format(
                "{\"error\":\"%s\",\"message\":\"%s\"}",
                status.getReasonPhrase(),
                error
        );

        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(body.getBytes()))
        );
    }

    public static class Config {
    }
}
