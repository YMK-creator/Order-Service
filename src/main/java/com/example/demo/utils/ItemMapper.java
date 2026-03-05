package com.example.demo.utils;

import com.example.demo.dto.item.ItemCreateDto;
import com.example.demo.dto.item.ItemResponseDto;
import com.example.demo.model.Item;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    Item toEntity(ItemCreateDto dto);

    ItemResponseDto toDto(Item item);
}
