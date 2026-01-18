package com.courier.dto.response;

public record StoreResponse(
        Long id,
        String name,
        Double lat,
        Double lng
) {
}
