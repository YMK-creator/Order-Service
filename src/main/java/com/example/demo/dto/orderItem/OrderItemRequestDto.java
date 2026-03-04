package com.example.demo.dto.orderItem;

import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderItemRequestDto {

    @Positive
    public Integer quantity;
}
