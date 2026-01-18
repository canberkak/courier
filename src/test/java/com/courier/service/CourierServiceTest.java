package com.courier.service;

import com.courier.dto.request.LocationRequest;
import com.courier.dto.response.TotalDistanceResponse;
import com.courier.event.CourierLocationEvent;
import com.courier.exception.ErrorType;
import com.courier.exception.ServiceException;
import com.courier.mapper.CourierMapper;
import com.courier.model.CourierLocation;
import com.courier.repository.CourierLocationRepository;
import com.courier.service.distance.DistanceCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourierServiceTest {

    @Mock
    private CourierLocationRepository courierLocationRepository;

    @Mock
    private CourierMapper courierMapper;

    @Mock
    private DistanceCalculator distanceCalculator;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CourierService courierService;

    @Test
    void saveLocation_shouldSaveAndPublishEvent() {
        // given
        var courierId = 1L;
        var request = new LocationRequest(40.9923, 29.1244, Instant.parse("2026-01-18T10:00:00Z"));
        var event = new CourierLocationEvent(courierId, request.lat(), request.lng(), request.time());
        when(courierMapper.toEvent(courierId, request)).thenReturn(event);

        // when
        courierService.saveLocation(courierId, request);

        // then
        var captor = ArgumentCaptor.forClass(CourierLocation.class);
        verify(courierLocationRepository).save(captor.capture());

        var savedLocation = captor.getValue();
        assertThat(savedLocation.getCourierId()).isEqualTo(courierId);
        assertThat(savedLocation.getLat()).isEqualTo(40.9923);
        assertThat(savedLocation.getLng()).isEqualTo(29.1244);

        verify(eventPublisher).publishEvent(event);
    }

    @Test
    void getTotalDistance_shouldCalculateDistance() {
        // given
        var courierId = 1L;
        var loc1 = createLocation(courierId, 40.0, 29.0);
        var loc2 = createLocation(courierId, 41.0, 30.0);
        var locations = List.of(loc1, loc2);

        when(courierLocationRepository.findByCourierIdOrderByTimeAsc(courierId)).thenReturn(locations);
        when(distanceCalculator.calculate(40.0, 29.0, 41.0, 30.0)).thenReturn(1000.5);
        when(courierMapper.toTotalDistanceResponse(courierId, 1001L))
                .thenReturn(new TotalDistanceResponse(courierId, 1001L));

        // when
        var result = courierService.getTotalDistance(courierId);

        // then
        assertThat(result.courierId()).isEqualTo(courierId);
        assertThat(result.totalDistance()).isEqualTo(1001L);
    }

    @Test
    void getTotalDistance_shouldThrowException_whenNoLocations() {
        // given
        var courierId = 999L;
        when(courierLocationRepository.findByCourierIdOrderByTimeAsc(courierId)).thenReturn(List.of());

        // when & then
        assertThatThrownBy(() -> courierService.getTotalDistance(courierId))
                .isInstanceOf(ServiceException.class)
                .satisfies(ex -> {
                    var serviceEx = (ServiceException) ex;
                    assertThat(serviceEx.getErrorType()).isEqualTo(ErrorType.COURIER_LOCATION_NOT_FOUND);
                });
    }

    private CourierLocation createLocation(Long courierId, Double lat, Double lng) {
        var location = new CourierLocation();
        location.setCourierId(courierId);
        location.setLat(lat);
        location.setLng(lng);
        location.setTime(Instant.now());
        return location;
    }
}
