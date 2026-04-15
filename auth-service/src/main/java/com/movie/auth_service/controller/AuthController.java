package com.movie.auth_service.controller;

import com.movie.auth_service.dto.LoginRequestDto;
import com.movie.auth_service.dto.LoginResponseDto;
import com.movie.auth_service.dto.RegisterRequestDto;
import com.movie.auth_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs for user authentication and registration")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates a user and returns a JWT token")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto requestDto) {
        return ResponseEntity.ok(authService.login(requestDto));
    }

    @PostMapping("/register")
    @Operation(summary = "User registration", description = "Registers a new CUSTOMER and returns a JWT token")
    public ResponseEntity<LoginResponseDto> register(@Valid @RequestBody RegisterRequestDto requestDto) {
        return ResponseEntity.ok(authService.register(requestDto));
    }

    /**
     * Protected endpoint — requires a valid JWT with ADMIN role.
     * The API Gateway passes X-User-Role header after token validation.
     * This endpoint is used to create THEATER_OWNER, THEATER_MANAGER, or ADMIN accounts.
     */
    @PostMapping("/admin/register")
    @Operation(
            summary = "Admin: create privileged user",
            description = "Creates a user with any role (ADMIN, THEATER_OWNER, THEATER_MANAGER). Requires ADMIN JWT.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<LoginResponseDto> adminRegister(
            @Valid @RequestBody RegisterRequestDto requestDto,
            @RequestHeader("X-User-Role") String callerRole) {
        if (!"ADMIN".equals(callerRole)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(authService.adminRegister(requestDto));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Issues a new JWT using a still-valid existing token")
    public ResponseEntity<LoginResponseDto> refresh(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(authService.refreshToken(token));
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate token", description = "Validates a JWT token — used internally by the gateway")
    public ResponseEntity<Boolean> validateToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return ResponseEntity.ok(authService.validateToken(token));
    }
}