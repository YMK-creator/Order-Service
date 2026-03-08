package com.example.demo.utils;

import com.example.demo.dto.order.OrderCreateDto;
import com.example.demo.dto.order.OrderResponseDto;
import com.example.demo.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "deleted", constant = "false")
    Order toEntity(OrderCreateDto dto);

    OrderResponseDto toDto(Order order);
}