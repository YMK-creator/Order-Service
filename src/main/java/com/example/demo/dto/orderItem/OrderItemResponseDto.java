package com.example.demo.dto.orderItem;


import com.example.demo.dto.item.ItemResponseDto;
import com.example.demo.dto.order.OrderResponseDto;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderItemResponseDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private OrderResponseDto order;

    private ItemResponseDto item;

    private Integer quantity;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
