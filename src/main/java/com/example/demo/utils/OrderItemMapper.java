package com.example.demo.utils;

import com.example.demo.dto.orderItem.OrderItemCreateDto;
import com.example.demo.dto.orderItem.OrderItemResponseDto;
import com.example.demo.model.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    OrderItem toEntity(OrderItemCreateDto dto);

    OrderItemResponseDto toDto(OrderItem orderItem);
}
