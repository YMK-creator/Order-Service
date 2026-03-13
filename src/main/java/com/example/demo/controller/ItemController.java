package com.example.demo.controller;

import com.example.demo.dto.item.ItemCreateDto;
import com.example.demo.dto.item.ItemRequestDto;
import com.example.demo.dto.item.ItemResponseDto;
import com.example.demo.service.ItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/items")
public class ItemController {
    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ResponseEntity<Page<ItemResponseDto>> getAllItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(itemService.getItems(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponseDto> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getItem(id));
    }

    @PostMapping("/{id}")
    public ResponseEntity<ItemResponseDto> createItem(
            @RequestBody @Valid ItemCreateDto itemCreateDto
    ){
        return ResponseEntity.ok(itemService.createItem(itemCreateDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ItemResponseDto> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequestDto requestDto
    ) {
        return ResponseEntity.ok(itemService.updateItem(id, requestDto));
    }

    @DeleteMapping
    public ResponseEntity<ItemResponseDto> deleteItem(
            @PathVariable Long id
    ){
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
