package com.movie.theater_service.mapper;
import com.movie.theater_service.dto.ShowtimeRequestDto;
import com.movie.theater_service.dto.ShowtimeResponseDto;
import com.movie.theater_service.entity.Showtime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ShowtimeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "availableSeats", source = "totalSeats")
    Showtime toEntity(ShowtimeRequestDto dto);

    ShowtimeResponseDto toDto(Showtime entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "availableSeats", ignore = true)
    void updateEntityFromDto(ShowtimeRequestDto dto, @MappingTarget Showtime entity);
}