package com.movie.user_service.service;
import com.movie.user_service.dto.UserInternalDto;
import com.movie.user_service.dto.UserRequestDto;
import com.movie.user_service.dto.UserResponseDto;

import java.util.List;

public interface UserService {

    UserResponseDto createUser(UserRequestDto requestDto);
    UserResponseDto adminCreateUser(UserRequestDto requestDto);

    UserResponseDto getUserById(Long id);

    UserResponseDto getUserByEmail(String email);

    List<UserResponseDto> getAllUsers();

    UserResponseDto updateUser(Long id, UserRequestDto requestDto, Long currentUserId, String currentUserRole);

    void deleteUser(Long id);
    UserInternalDto getUserByEmailInternal(String email);
}
