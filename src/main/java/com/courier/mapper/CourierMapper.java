package com.courier.mapper;

import com.courier.dto.request.LocationRequest;
import com.courier.dto.response.TotalDistanceResponse;
import com.courier.event.CourierLocationEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CourierMapper {

    @Mapping(target = "courierId", source = "courierId")
    @Mapping(target = "lat", source = "request.lat")
    @Mapping(target = "lng", source = "request.lng")
    @Mapping(target = "time", source = "request.time")
    CourierLocationEvent toEvent(Long courierId, LocationRequest request);

    TotalDistanceResponse toTotalDistanceResponse(Long courierId, Long totalDistance);
}
