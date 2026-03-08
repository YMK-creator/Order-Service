package com.example.demo.dto.order;

import com.example.demo.annotation.OrderEnum;
import com.example.demo.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateDto {

    @NotNull
    private Long userId;

    @OrderEnum(targetClassType = OrderStatus.class,
            message = "Validation type must be : NEW, PROCESSING, SHIPPED, DELIVERED, CANCELLED")
    private OrderStatus status;

    @Positive
    private BigDecimal totalPrice;
}
