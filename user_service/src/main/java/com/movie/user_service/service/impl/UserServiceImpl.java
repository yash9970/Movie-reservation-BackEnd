package com.movie.user_service.service.impl;
import com.movie.user_service.dto.UserInternalDto;
import com.movie.user_service.dto.UserRequestDto;
import com.movie.user_service.dto.UserResponseDto;
import com.movie.user_service.entity.User;
import com.movie.user_service.exception.DuplicateEmailException;
import com.movie.user_service.exception.UserNotFoundException;
import com.movie.user_service.mapper.UserMapper;
import com.movie.user_service.repository.UserRepository;
import com.movie.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponseDto createUser(UserRequestDto requestDto) {
        log.info("Creating user with email: {}", requestDto.email());
        if (userRepository.existsByEmail(requestDto.email())) {
            throw new DuplicateEmailException("User with email " + requestDto.email() + " already exists");
        }

        User user = userMapper.toEntity(requestDto);
        User savedUser = userRepository.save(user);

        log.info("User created successfully with ID: {}", savedUser.getId());

        return userMapper.toDto(savedUser);
    }
    @Override
    public UserResponseDto adminCreateUser(UserRequestDto requestDto){
        log.info("Creating user with email: {}", requestDto.email());
        if (userRepository.existsByEmail(requestDto.email())) {
            throw new DuplicateEmailException("User with email " + requestDto.email() + " already exists");
        }
        User user = userMapper.toEntity(requestDto);
        User savedUser = userRepository.save(user);

        log.info("User created successfully with ID: {}", savedUser.getId());

        return userMapper.toDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long id) {
        log.info("Fetching user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        return userMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getUserByEmail(String email) {
        log.info("Fetching user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        return userMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAllUsers() {
        log.info("Fetching all users");

        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponseDto updateUser(Long id, UserRequestDto requestDto, Long currentUserId, String currentUserRole) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        // Security check: Admins cannot arbitrarily modify Customer accounts
        if ("ADMIN".equals(currentUserRole)) {
             if ("CUSTOMER".equals(user.getRole().name()) && !id.equals(currentUserId)) {
                  throw new RuntimeException("Admins cannot modify Customer accounts directly");
             }
        } else {
             // Non-admins can only update themselves
             if (!id.equals(currentUserId)) {
                  throw new RuntimeException("You can only modify your own account");
             }
        }

        if (!user.getEmail().equals(requestDto.email()) && userRepository.existsByEmail(requestDto.email())) {
            throw new DuplicateEmailException("User with email " + requestDto.email() + " already exists");
        }

        userMapper.updateEntityFromDto(requestDto, user);
        User updatedUser = userRepository.save(user);

        log.info("User updated successfully with ID: {}", updatedUser.getId());
        return userMapper.toDto(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        userRepository.delete(user);
        log.info("User deleted successfully with ID: {}", id);
    }
    @Override
    @Transactional(readOnly = true)
    public UserInternalDto getUserByEmailInternal(String email) {
        log.info("Fetching user (internal) by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        return userMapper.toInternalDto(user);
    }
}
