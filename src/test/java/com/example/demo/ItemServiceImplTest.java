package com.example.demo;

import com.example.demo.dto.item.ItemCreateDto;
import com.example.demo.dto.item.ItemRequestDto;
import com.example.demo.dto.item.ItemResponseDto;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Item;
import com.example.demo.repository.ItemRepository;
import com.example.demo.service.impl.ItemServiceImpl;
import com.example.demo.utils.ItemMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ItemServiceImplTest {

    @InjectMocks
    private ItemServiceImpl itemService;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemMapper itemMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetItems() {
        Pageable pageable = PageRequest.of(0, 10);
        Item item = new Item();
        item.setId(1L);
        item.setName("Test Item");

        Page<Item> page = new PageImpl<>(List.of(item));
        when(itemRepository.findAll(pageable)).thenReturn(page);

        ItemResponseDto dto = new ItemResponseDto();
        dto.setId(1L);
        when(itemMapper.toDto(item)).thenReturn(dto);

        Page<ItemResponseDto> result = itemService.getItems(0, 10);

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
        verify(itemRepository).findAll(pageable);
    }

    @Test
    void testGetItem_Found() {
        Item item = new Item();
        item.setId(1L);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        ItemResponseDto dto = new ItemResponseDto();
        when(itemMapper.toDto(item)).thenReturn(dto);

        ItemResponseDto result = itemService.getItem(1L);

        assertEquals(dto, result);
    }

    @Test
    void testGetItem_NotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.getItem(1L));
    }

    @Test
    void testCreateItem() {
        ItemCreateDto createDto = new ItemCreateDto();
        Item item = new Item();
        item.setId(1L);

        when(itemMapper.toEntity(createDto)).thenReturn(item);
        when(itemRepository.save(item)).thenReturn(item);

        ItemResponseDto dto = new ItemResponseDto();
        when(itemMapper.toDto(item)).thenReturn(dto);

        ItemResponseDto result = itemService.createItem(createDto);

        assertEquals(dto, result);
        verify(itemRepository).save(item);
    }

    @Test
    void testUpdateItem_Found() {
        ItemRequestDto requestDto = new ItemRequestDto();
        requestDto.setName("Updated Item");
        requestDto.setPrice(BigDecimal.valueOf(50.0));

        Item item = new Item();
        item.setId(1L);
        item.setName("Old Item");
        item.setPrice(BigDecimal.valueOf(30.0));

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);

        ItemResponseDto dto = new ItemResponseDto();
        when(itemMapper.toDto(item)).thenReturn(dto);

        ItemResponseDto result = itemService.updateItem(1L, requestDto);

        assertEquals(dto, result);
        assertEquals("Updated Item", item.getName());
        assertEquals(BigDecimal.valueOf(50.0), item.getPrice());
        verify(itemRepository).save(item);
    }

    @Test
    void testUpdateItem_NotFound() {
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> itemService.updateItem(1L, new ItemRequestDto()));
    }

    @Test
    void testDeleteItem() {
        itemService.deleteItem(1L);
        verify(itemRepository).deleteById(1L);
    }
}