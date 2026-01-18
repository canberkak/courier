package com.courier.mapper;

import com.courier.dto.response.StoreResponse;
import com.courier.model.Store;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StoreMapper {

    StoreResponse toResponse(Store store);

    List<StoreResponse> toResponseList(List<Store> stores);
}
