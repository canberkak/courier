package com.courier.controller;

import com.courier.dto.response.StoreResponse;
import com.courier.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/stores")
public class StoreController {

    private final StoreService storeService;

    @GetMapping
    public List<StoreResponse> getAllStores() {
        return storeService.getAllStoresAsResponse();
    }
}
