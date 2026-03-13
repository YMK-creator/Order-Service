package com.example.demo.dto.order;

import com.example.demo.dto.orderItem.OrderItemResponseDto;
import com.example.demo.dto.UserDto;
import com.example.demo.model.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private OrderStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private UserDto user;
    private List<OrderItemResponseDto> items;
}
