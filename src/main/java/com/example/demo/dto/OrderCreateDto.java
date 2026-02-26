package com.example.demo.dto;

import com.example.demo.annotation.OrderEnum;
import com.example.demo.model.OrderStatus;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderCreateDto {

    @OrderEnum(targetClassType = OrderStatus.class,
            message = "Validation type must be : NEW, PROCESSING, SHIPPED, DELIVERED, CANCELLED")
    private OrderStatus status;

    @Positive
    private BigDecimal totalPrice;
}
