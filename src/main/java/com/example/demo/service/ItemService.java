package com.example.demo.service;

import com.example.demo.dto.item.ItemCreateDto;
import com.example.demo.dto.item.ItemRequestDto;
import com.example.demo.dto.item.ItemResponseDto;
import org.springframework.data.domain.Page;

public interface ItemService {

    Page<ItemResponseDto> getItems(int page, int size);

    ItemResponseDto getItem(Long id);

    ItemResponseDto createItem(ItemCreateDto itemCreateDto);

    ItemResponseDto updateItem(Long id, ItemRequestDto itemRequestDto);

    void deleteItem(Long id);
}
