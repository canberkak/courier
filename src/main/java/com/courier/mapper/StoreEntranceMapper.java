package com.courier.mapper;

import com.courier.dto.response.StoreEntranceResponse;
import com.courier.model.StoreEntrance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StoreEntranceMapper {

    @Mapping(target = "storeName", source = "store.name")
    StoreEntranceResponse toResponse(StoreEntrance entrance);

    List<StoreEntranceResponse> toResponseList(List<StoreEntrance> entrances);
}
