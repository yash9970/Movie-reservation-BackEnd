package com.movie.booking_service.mapper;
import com.movie.booking_service.dto.BookingRequestDto;
import com.movie.booking_service.dto.BookingResponseDto;
import com.movie.booking_service.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookingReference", ignore = true)
    @Mapping(target = "movieId", ignore = true)
    @Mapping(target = "theaterId", ignore = true)
    @Mapping(target = "totalAmount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "paymentStatus", ignore = true)
    @Mapping(target = "bookingDateTime", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Booking toEntity(BookingRequestDto dto);

    BookingResponseDto toDto(Booking entity);
}