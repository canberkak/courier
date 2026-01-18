package com.courier.service;

import com.courier.dto.request.LocationRequest;
import com.courier.dto.response.TotalDistanceResponse;
import com.courier.exception.ErrorType;
import com.courier.exception.ServiceException;
import com.courier.mapper.CourierMapper;
import com.courier.model.CourierLocation;
import com.courier.repository.CourierLocationRepository;
import com.courier.service.distance.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class CourierService {

    private final CourierLocationRepository courierLocationRepository;
    private final CourierMapper courierMapper;
    private final DistanceCalculator distanceCalculator;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void saveLocation(Long courierId, LocationRequest request) {
        var location = new CourierLocation();
        location.setCourierId(courierId);
        location.setLat(request.lat());
        location.setLng(request.lng());
        location.setTime(request.time());
        courierLocationRepository.save(location);

        log.info("Location saved for courier {}: lat={}, lng={}, time={}",
                courierId, request.lat(), request.lng(), request.time());

        eventPublisher.publishEvent(courierMapper.toEvent(courierId, request));
    }

    public TotalDistanceResponse getTotalDistance(Long courierId) {
        var locations = courierLocationRepository.findByCourierIdOrderByTimeAsc(courierId);

        if (locations.isEmpty()) {
            throw new ServiceException(ErrorType.COURIER_LOCATION_NOT_FOUND, courierId);
        }

        var totalDistance = 0.0;
        for (int i = 1; i < locations.size(); i++) {
            var prev = locations.get(i - 1);
            var curr = locations.get(i);
            totalDistance += distanceCalculator.calculate(
                    prev.getLat(), prev.getLng(),
                    curr.getLat(), curr.getLng()
            );
        }

        return courierMapper.toTotalDistanceResponse(courierId, Math.round(totalDistance));
    }
}
