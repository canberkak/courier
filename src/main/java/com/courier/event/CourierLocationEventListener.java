package com.courier.event;

import com.courier.service.StoreEntranceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@RequiredArgsConstructor
@Component
public class CourierLocationEventListener {

    private final StoreEntranceService storeEntranceService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCourierLocation(CourierLocationEvent event) {
        log.info("Received location event for courier {}", event.courierId());
        storeEntranceService.checkAndLogEntrance(
                event.courierId(),
                event.lat(),
                event.lng(),
                event.time()
        );
    }
}
