package com.courier.controller;

import com.courier.dto.request.LocationRequest;
import com.courier.dto.response.StoreEntranceResponse;
import com.courier.dto.response.TotalDistanceResponse;
import com.courier.service.CourierService;
import com.courier.service.StoreEntranceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/couriers")
public class CourierController {

    private final CourierService courierService;
    private final StoreEntranceService storeEntranceService;

    @PostMapping("/{courierId}/locations")
    @ResponseStatus(HttpStatus.CREATED)
    public void saveLocation(@PathVariable @Positive Long courierId,
                             @RequestBody @Valid LocationRequest request) {
        courierService.saveLocation(courierId, request);
    }

    @GetMapping("/{courierId}/total-distance")
    public TotalDistanceResponse getTotalDistance(@PathVariable @Positive Long courierId) {
        return courierService.getTotalDistance(courierId);
    }

    @GetMapping("/{courierId}/store-entrances")
    public List<StoreEntranceResponse> getStoreEntrances(@PathVariable @Positive Long courierId) {
        return storeEntranceService.getEntrancesByCourierId(courierId);
    }
}
