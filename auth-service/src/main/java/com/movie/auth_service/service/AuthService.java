package com.movie.auth_service.service;

import com.movie.auth_service.dto.LoginRequestDto;
import com.movie.auth_service.dto.LoginResponseDto;
import com.movie.auth_service.dto.RegisterRequestDto;

public interface AuthService {

    LoginResponseDto login(LoginRequestDto requestDto);

    LoginResponseDto register(RegisterRequestDto requestDto);

    LoginResponseDto adminRegister(RegisterRequestDto requestDto);

    LoginResponseDto refreshToken(String token);

    boolean validateToken(String token);
}