package com.movie.user_service.mapper;
import com.movie.user_service.dto.UserInternalDto;
import com.movie.user_service.dto.UserRequestDto;
import com.movie.user_service.dto.UserResponseDto;
import com.movie.user_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    User toEntity(UserRequestDto dto);

    UserResponseDto toDto(User entity);
    UserInternalDto toInternalDto(User entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    void updateEntityFromDto(UserRequestDto dto, @MappingTarget User entity);
}