package com.movie.auth_service.service.impl;

import com.movie.auth_service.client.UserClient;
import com.movie.auth_service.dto.LoginRequestDto;
import com.movie.auth_service.dto.LoginResponseDto;
import com.movie.auth_service.dto.RegisterRequestDto;
import com.movie.auth_service.exception.AuthenticationException;
import com.movie.auth_service.security.JwtTokenProvider;
import com.movie.auth_service.service.AuthService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserClient userClient;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // ─────────────────────────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────────────────────────
    @Override
    public LoginResponseDto login(LoginRequestDto requestDto) {
        log.info("Login attempt for email: {}", requestDto.email());

        try {
            Map<String, Object> userData = userClient.getUserByEmail(requestDto.email());

            String storedPassword = (String) userData.get("password");
            if (storedPassword == null || storedPassword.isBlank()) {
                throw new AuthenticationException("Corrupted user account — contact support");
            }

            if (!passwordEncoder.matches(requestDto.password(), storedPassword)) {
                throw new AuthenticationException("Invalid email or password");
            }

            Boolean isActive = (Boolean) userData.get("isActive");
            if (Boolean.FALSE.equals(isActive)) {
                throw new AuthenticationException("Account is deactivated — contact support");
            }

            Long userId   = ((Number) userData.get("id")).longValue();
            String email  = (String)  userData.get("email");
            String role   = (String)  userData.get("role");

            String token = jwtTokenProvider.generateToken(userId, email, role);
            log.info("Login successful for user: {} | role: {}", email, role);
            return new LoginResponseDto(token, userId, email, role, jwtExpiration);

        } catch (FeignException.NotFound e) {
            throw new AuthenticationException("Invalid email or password");
        } catch (FeignException e) {
            log.error("User-service communication error during login: {}", e.getMessage());
            throw new AuthenticationException("Authentication service temporarily unavailable");
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // REGISTER (public — always creates CUSTOMER)
    // ─────────────────────────────────────────────────────────────────
    @Override
    public LoginResponseDto register(RegisterRequestDto requestDto) {
        log.info("Public registration attempt for email: {}", requestDto.email());
        // Force CUSTOMER role on public registration — ignore any role in the request
        return createUserAndIssueToken(requestDto, "CUSTOMER");
    }

    // ─────────────────────────────────────────────────────────────────
    // ADMIN REGISTER (protected — caller must be ADMIN)
    // ─────────────────────────────────────────────────────────────────
    @Override
    public LoginResponseDto adminRegister(RegisterRequestDto requestDto) {
        log.info("Admin-controlled registration for email: {} with role: {}",
                requestDto.email(), requestDto.role());

        String targetRole = (requestDto.role() != null && !requestDto.role().toString().isBlank())
                ? requestDto.role().toString()
                : "CUSTOMER";

        return createUserAndIssueToken(requestDto, targetRole);
    }

    // ─────────────────────────────────────────────────────────────────
    // REFRESH TOKEN
    // ─────────────────────────────────────────────────────────────────
    @Override
    public LoginResponseDto refreshToken(String token) {
        log.info("Token refresh requested");

        if (!jwtTokenProvider.validateToken(token)) {
            throw new AuthenticationException("Invalid or expired token — please login again");
        }

        Long   userId = jwtTokenProvider.getUserIdFromToken(token);
        String email  = jwtTokenProvider.getEmailFromToken(token);
        String role   = jwtTokenProvider.getRoleFromToken(token);

        String newToken = jwtTokenProvider.generateToken(userId, email, role);
        log.info("Token refreshed for user: {}", email);
        return new LoginResponseDto(newToken, userId, email, role, jwtExpiration);
    }

    // ─────────────────────────────────────────────────────────────────
    // VALIDATE
    // ─────────────────────────────────────────────────────────────────
    @Override
    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    // ─────────────────────────────────────────────────────────────────
    // SHARED PRIVATE HELPER
    // ─────────────────────────────────────────────────────────────────
    private LoginResponseDto createUserAndIssueToken(RegisterRequestDto requestDto, String role) {
        try {
            Map<String, Object> userRequest = new HashMap<>();
            userRequest.put("firstName",   requestDto.firstName());
            userRequest.put("lastName",    requestDto.lastName());
            userRequest.put("email",       requestDto.email());
            userRequest.put("phoneNumber", requestDto.phoneNumber());
            userRequest.put("password",    passwordEncoder.encode(requestDto.password()));
            userRequest.put("role",        role);

            Map<String, Object> createdUser = userClient.createUser(userRequest);
            if (createdUser == null || createdUser.get("id") == null) {
                log.error("User-service returned invalid response after creation: {}", createdUser);
                throw new AuthenticationException("Failed to process account creation details");
            }

            Long   userId    = ((Number) createdUser.get("id")).longValue();
            String email     = (String)  createdUser.get("email");
            String userRole  = String.valueOf(createdUser.get("role"));

            String token = jwtTokenProvider.generateToken(userId, email, userRole);
            log.info("User created: {} | role: {}", email, userRole);
            return new LoginResponseDto(token, userId, email, userRole, jwtExpiration);

        } catch (FeignException.Conflict e) {
            throw new AuthenticationException("A user with this email already exists");
        } catch (FeignException e) {
            log.error("User-service communication error during registration: {}", e.getMessage());
            throw new AuthenticationException("Registration service temporarily unavailable");
        }
    }
}