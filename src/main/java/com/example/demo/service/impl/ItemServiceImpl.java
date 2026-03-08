package com.example.demo.service.impl;

import com.example.demo.dto.item.ItemCreateDto;
import com.example.demo.dto.item.ItemRequestDto;
import com.example.demo.dto.item.ItemResponseDto;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Item;
import com.example.demo.repository.ItemRepository;
import com.example.demo.service.ItemService;
import com.example.demo.utils.ItemMapper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public ItemServiceImpl(ItemRepository ItemRepository, ItemMapper itemMapper) {
        this.itemRepository = ItemRepository;
        this.itemMapper = itemMapper;
    }

    @Override
    public Page<ItemResponseDto> getItems(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return itemRepository.findAll(pageable)
                .map(itemMapper::toDto);
    }

    @Override
    public ItemResponseDto getItem(Long id) {
        return itemMapper.toDto(itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Item not found")));
    }

    @Override
    public ItemResponseDto createItem(ItemCreateDto itemCreateDto) {
        return itemMapper.toDto(itemRepository.save(itemMapper.toEntity(itemCreateDto)));
    }

    @Override
    @Transactional
    public ItemResponseDto updateItem(Long id, ItemRequestDto itemRequestDto) {
        Item item = itemRepository.findById(id).orElseThrow(() -> new NotFoundException("Item not found"));

        if (itemRequestDto.getName() != null)  item.setName(itemRequestDto.getName());
        if (itemRequestDto.getPrice() != null)  item.setPrice(itemRequestDto.getPrice());

        item = itemRepository.save(item);

        return itemMapper.toDto(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }
}
