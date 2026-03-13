package com.example.demo.dto.item;

import com.example.demo.dto.orderItem.OrderItemResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemResponseDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private BigDecimal price;

    private List<OrderItemResponseDto> orderItems;
}
