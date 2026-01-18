package com.courier.controller;

import com.courier.dto.request.LocationRequest;
import com.courier.dto.response.StoreEntranceResponse;
import com.courier.dto.response.TotalDistanceResponse;
import com.courier.service.CourierService;
import com.courier.service.StoreEntranceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourierController.class)
class CourierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @MockitoBean
    private CourierService courierService;

    @MockitoBean
    private StoreEntranceService storeEntranceService;

    @Test
    void saveLocation_shouldReturn201() throws Exception {
        // given
        var courierId = 1L;
        var request = new LocationRequest(40.9923, 29.1244, Instant.parse("2024-01-18T10:00:00Z"));

        // when & then
        mockMvc.perform(post("/api/v1/couriers/{courierId}/locations", courierId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(courierService).saveLocation(eq(courierId), any(LocationRequest.class));
    }

    @Test
    void saveLocation_shouldReturn400_whenLatitudeInvalid() throws Exception {
        // given
        var courierId = 1L;
        var request = new LocationRequest(999.0, 29.1244, Instant.parse("2024-01-18T10:00:00Z"));

        // when & then
        mockMvc.perform(post("/api/v1/couriers/{courierId}/locations", courierId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saveLocation_shouldReturn400_whenCourierIdNotPositive() throws Exception {
        // given
        var courierId = -1L;
        var request = new LocationRequest(40.9923, 29.1244, Instant.parse("2024-01-18T10:00:00Z"));

        // when & then
        mockMvc.perform(post("/api/v1/couriers/{courierId}/locations", courierId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTotalDistance_shouldReturnDistance() throws Exception {
        // given
        var courierId = 1L;
        var response = new TotalDistanceResponse(courierId, 16976L);
        when(courierService.getTotalDistance(courierId)).thenReturn(response);

        // when & then
        mockMvc.perform(get("/api/v1/couriers/{courierId}/total-distance", courierId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courierId").value(courierId))
                .andExpect(jsonPath("$.totalDistance").value(16976));
    }

    @Test
    void getStoreEntrances_shouldReturnEntrances() throws Exception {
        // given
        var courierId = 1L;
        var entrances = List.of(
                new StoreEntranceResponse(1L, courierId, "Ataşehir MMM Migros", Instant.parse("2024-01-18T10:00:00Z"))
        );
        when(storeEntranceService.getEntrancesByCourierId(courierId)).thenReturn(entrances);

        // when & then
        mockMvc.perform(get("/api/v1/couriers/{courierId}/store-entrances", courierId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].storeName").value("Ataşehir MMM Migros"));
    }
}
