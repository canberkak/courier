package com.courier.service;

import com.courier.config.StoreEntranceProperties;
import com.courier.dto.response.StoreEntranceResponse;
import com.courier.mapper.StoreEntranceMapper;
import com.courier.model.Store;
import com.courier.model.StoreEntrance;
import com.courier.repository.StoreEntranceRepository;
import com.courier.service.distance.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class StoreEntranceService {

    private final StoreService storeService;
    private final StoreEntranceRepository storeEntranceRepository;
    private final StoreEntranceMapper storeEntranceMapper;
    private final DistanceCalculator distanceCalculator;
    private final StoreEntranceProperties properties;

    @Transactional
    public void checkAndLogEntrance(Long courierId, Double lat, Double lng, Instant time) {
        storeService.getAllStores().stream()
                .filter(store -> distanceCalculator.calculate(lat, lng, store.getLat(), store.getLng()) <= properties.radiusMeters())
                .forEach(store -> handleStoreEntry(courierId, store, time));
    }

    private void handleStoreEntry(Long courierId, Store store, Instant time) {
        var thresholdTime = time.minusSeconds(properties.reentryThresholdSeconds());
        var recentEntryExists = storeEntranceRepository
                .existsByCourierIdAndStoreIdAndEntryTimeAfter(courierId, store.getId(), thresholdTime);

        if (recentEntryExists) {
            return;
        }

        var entrance = new StoreEntrance();
        entrance.setCourierId(courierId);
        entrance.setStore(store);
        entrance.setEntryTime(time);
        storeEntranceRepository.save(entrance);

        log.info("Courier {} entered store {} at {}", courierId, store.getName(), time);
    }

    public List<StoreEntranceResponse> getEntrancesByCourierId(Long courierId) {
        return storeEntranceMapper.toResponseList(
                storeEntranceRepository.findByCourierIdOrderByEntryTimeDesc(courierId));
    }
}
