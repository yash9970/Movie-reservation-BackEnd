package com.movie.movie_service.mapper;
import com.movie.movie_service.dto.MovieRequestDto;
import com.movie.movie_service.dto.MovieResponseDto;
import com.movie.movie_service.entity.Movie;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MovieMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Movie toEntity(MovieRequestDto dto);

    MovieResponseDto toDto(Movie entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(MovieRequestDto dto, @MappingTarget Movie entity);
}