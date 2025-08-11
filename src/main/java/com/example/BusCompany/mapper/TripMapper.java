package com.example.BusCompany.mapper;

import com.example.BusCompany.dto.response.TripResponse;
import com.example.BusCompany.entity.Trip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TripMapper {

    @Mapping(source = "driver.user.name", target = "driverName")
    @Mapping(source = "vehicle.vehicleType", target = "vehicleType") // hoặc vehicle.name nếu bạn có
    @Mapping(source = "driverStatus", target = "driverStatus")
    @Mapping(source = "tripStatus", target = "tripStatus")
    TripResponse toTripResponse(Trip trip);
}
