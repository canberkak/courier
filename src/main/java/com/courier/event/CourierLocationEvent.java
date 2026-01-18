package com.courier.event;

import java.time.Instant;

public record CourierLocationEvent(
        Long courierId,
        Double lat,
        Double lng,
        Instant time
) {
}
