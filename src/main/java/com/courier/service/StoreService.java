package com.courier.service;

import com.courier.dto.response.StoreResponse;
import com.courier.mapper.StoreMapper;
import com.courier.model.Store;
import com.courier.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class StoreService {

    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;

    @Cacheable("stores")
    public List<Store> getAllStores() {
        return storeRepository.findAll();
    }

    public List<StoreResponse> getAllStoresAsResponse() {
        return storeMapper.toResponseList(getAllStores());
    }
}
