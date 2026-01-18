package com.courier.controller;

import com.courier.dto.response.StoreResponse;
import com.courier.service.StoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StoreController.class)
class StoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StoreService storeService;

    @Test
    void getAllStores_shouldReturnStores() throws Exception {
        // given
        var stores = List.of(
                new StoreResponse(1L, "Ataşehir MMM Migros", 40.9923307, 29.1244229),
                new StoreResponse(2L, "Caddebostan MMM Migros", 40.9632463, 29.0630908)
        );
        when(storeService.getAllStoresAsResponse()).thenReturn(stores);

        // when & then
        mockMvc.perform(get("/api/v1/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ataşehir MMM Migros"))
                .andExpect(jsonPath("$[1].name").value("Caddebostan MMM Migros"));
    }

    @Test
    void getAllStores_shouldReturnEmptyList_whenNoStores() throws Exception {
        // given
        when(storeService.getAllStoresAsResponse()).thenReturn(List.of());

        // when & then
        mockMvc.perform(get("/api/v1/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
