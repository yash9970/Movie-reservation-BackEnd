package com.movie.theater_service.mapper;
import com.movie.theater_service.dto.TheaterRequestDto;
import com.movie.theater_service.dto.TheaterResponseDto;
import com.movie.theater_service.entity.Theater;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TheaterMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    Theater toEntity(TheaterRequestDto dto);

    TheaterResponseDto toDto(Theater entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    void updateEntityFromDto(TheaterRequestDto dto, @MappingTarget Theater entity);
}