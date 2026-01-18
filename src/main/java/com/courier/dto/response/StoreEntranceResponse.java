package com.courier.dto.response;

import java.time.Instant;

public record StoreEntranceResponse(
        Long id,
        Long courierId,
        String storeName,
        Instant entryTime
) {
}
