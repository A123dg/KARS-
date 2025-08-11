package com.example.BusCompany.mapper;

import com.example.BusCompany.dto.request.BookingRequest;
import com.example.BusCompany.dto.request.UpdateBookingRequest;
import com.example.BusCompany.entity.Booking;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BookingMapper {
    @Mapping(target="trip", ignore = true)
    Booking toBooking(BookingRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateBookingFromDto(UpdateBookingRequest request,@MappingTarget Booking booking);
}
