package com.courier.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "store.entrance")
public record StoreEntranceProperties(
        double radiusMeters,
        long reentryThresholdSeconds
) {
}
