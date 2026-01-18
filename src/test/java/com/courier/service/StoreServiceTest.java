package com.courier.service;

import com.courier.dto.response.StoreResponse;
import com.courier.mapper.StoreMapper;
import com.courier.model.Store;
import com.courier.repository.StoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreServiceTest {

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private StoreMapper storeMapper;

    @InjectMocks
    private StoreService storeService;

    @Test
    void getAllStores_shouldReturnStores() {
        // given
        var store1 = createStore(1L, "Ataşehir MMM Migros");
        var store2 = createStore(2L, "Caddebostan MMM Migros");
        var stores = List.of(store1, store2);

        when(storeRepository.findAll()).thenReturn(stores);

        // when
        var result = storeService.getAllStores();

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Ataşehir MMM Migros");
    }

    @Test
    void getAllStoresAsResponse_shouldReturnResponses() {
        // given
        var store1 = createStore(1L, "Ataşehir MMM Migros");
        var stores = List.of(store1);
        var responses = List.of(new StoreResponse(1L, "Ataşehir MMM Migros", 40.9923307, 29.1244229));

        when(storeRepository.findAll()).thenReturn(stores);
        when(storeMapper.toResponseList(stores)).thenReturn(responses);

        // when
        var result = storeService.getAllStoresAsResponse();

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Ataşehir MMM Migros");
    }

    private Store createStore(Long id, String name) {
        var store = new Store();
        store.setId(id);
        store.setName(name);
        store.setLat(40.9923307);
        store.setLng(29.1244229);
        return store;
    }
}
