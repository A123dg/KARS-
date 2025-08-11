package com.example.BusCompany.mapper;

import com.example.BusCompany.dto.response.InvoiceResponse;
import com.example.BusCompany.entity.Invoice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {
    @Mapping(source = "booking.trip.departureLocation", target = "departureLocation")
    @Mapping(source = "booking.trip.arrivalLocation", target = "arrivalLocation")
    @Mapping(source = "booking.trip.departureTime", target = "departureTime")
    InvoiceResponse toInvoiceResponse(Invoice invoice);
}
