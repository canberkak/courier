package com.courier.service;

import com.courier.config.StoreEntranceProperties;
import com.courier.dto.response.StoreEntranceResponse;
import com.courier.mapper.StoreEntranceMapper;
import com.courier.model.Store;
import com.courier.model.StoreEntrance;
import com.courier.repository.StoreEntranceRepository;
import com.courier.service.distance.DistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreEntranceServiceTest {

    @Mock
    private StoreService storeService;

    @Mock
    private StoreEntranceRepository storeEntranceRepository;

    @Mock
    private StoreEntranceMapper storeEntranceMapper;

    @Mock
    private DistanceCalculator distanceCalculator;

    private StoreEntranceService storeEntranceService;

    @BeforeEach
    void setUp() {
        var properties = new StoreEntranceProperties(100.0, 60L);
        storeEntranceService = new StoreEntranceService(
                storeService, storeEntranceRepository, storeEntranceMapper, distanceCalculator, properties);
    }

    @Test
    void checkAndLogEntrance_shouldLogEntrance_whenWithinRadius() {
        // given
        var courierId = 1L;
        var lat = 40.9923;
        var lng = 29.1244;
        var time = Instant.parse("2026-01-18T10:00:00Z");

        var store = createStore(1L, "Ataşehir MMM Migros", 40.9923307, 29.1244229);
        when(storeService.getAllStores()).thenReturn(List.of(store));
        when(distanceCalculator.calculate(lat, lng, store.getLat(), store.getLng())).thenReturn(50.0);
        when(storeEntranceRepository.existsByCourierIdAndStoreIdAndEntryTimeAfter(any(), any(), any()))
                .thenReturn(false);

        // when
        storeEntranceService.checkAndLogEntrance(courierId, lat, lng, time);

        // then
        var captor = ArgumentCaptor.forClass(StoreEntrance.class);
        verify(storeEntranceRepository).save(captor.capture());

        var savedEntrance = captor.getValue();
        assertThat(savedEntrance.getCourierId()).isEqualTo(courierId);
        assertThat(savedEntrance.getStore()).isEqualTo(store);
    }

    @Test
    void checkAndLogEntrance_shouldNotLogEntrance_whenOutsideRadius() {
        // given
        var courierId = 1L;
        var lat = 40.0;
        var lng = 29.0;
        var time = Instant.parse("2026-01-18T10:00:00Z");

        var store = createStore(1L, "Ataşehir MMM Migros", 40.9923307, 29.1244229);
        when(storeService.getAllStores()).thenReturn(List.of(store));
        when(distanceCalculator.calculate(lat, lng, store.getLat(), store.getLng())).thenReturn(200.0);

        // when
        storeEntranceService.checkAndLogEntrance(courierId, lat, lng, time);

        // then
        verify(storeEntranceRepository, never()).save(any());
    }

    @Test
    void checkAndLogEntrance_shouldNotLogEntrance_whenRecentEntryExists() {
        // given
        var courierId = 1L;
        var lat = 40.9923;
        var lng = 29.1244;
        var time = Instant.parse("2026-01-18T10:00:00Z");

        var store = createStore(1L, "Ataşehir MMM Migros", 40.9923307, 29.1244229);
        when(storeService.getAllStores()).thenReturn(List.of(store));
        when(distanceCalculator.calculate(lat, lng, store.getLat(), store.getLng())).thenReturn(50.0);
        when(storeEntranceRepository.existsByCourierIdAndStoreIdAndEntryTimeAfter(eq(courierId), eq(1L), any()))
                .thenReturn(true);

        // when
        storeEntranceService.checkAndLogEntrance(courierId, lat, lng, time);

        // then
        verify(storeEntranceRepository, never()).save(any());
    }

    @Test
    void getEntrancesByCourierId_shouldReturnEntrances() {
        // given
        var courierId = 1L;
        var entrances = List.of(new StoreEntrance());
        var responses = List.of(
                new StoreEntranceResponse(1L, courierId, "Ataşehir MMM Migros", Instant.now())
        );

        when(storeEntranceRepository.findByCourierIdOrderByEntryTimeDesc(courierId)).thenReturn(entrances);
        when(storeEntranceMapper.toResponseList(entrances)).thenReturn(responses);

        // when
        var result = storeEntranceService.getEntrancesByCourierId(courierId);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).storeName()).isEqualTo("Ataşehir MMM Migros");
    }

    private Store createStore(Long id, String name, Double lat, Double lng) {
        var store = new Store();
        store.setId(id);
        store.setName(name);
        store.setLat(lat);
        store.setLng(lng);
        return store;
    }
}
