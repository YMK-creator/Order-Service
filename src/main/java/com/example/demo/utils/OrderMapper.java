package com.example.demo.utils;

import com.example.demo.dto.order.OrderCreateDto;
import com.example.demo.dto.order.OrderResponseDto;
import com.example.demo.model.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    Order toEntity(OrderCreateDto dto);

    OrderResponseDto toDto(Order order);
}
