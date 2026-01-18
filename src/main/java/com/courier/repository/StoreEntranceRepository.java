package com.courier.repository;

import com.courier.model.StoreEntrance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface StoreEntranceRepository extends JpaRepository<StoreEntrance, Long> {

    boolean existsByCourierIdAndStoreIdAndEntryTimeAfter(Long courierId, Long storeId, Instant time);

    List<StoreEntrance> findByCourierIdOrderByEntryTimeDesc(Long courierId);
}
