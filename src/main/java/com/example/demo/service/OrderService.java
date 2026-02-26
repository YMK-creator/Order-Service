package com.example.demo.service;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderService {
    public Page<Order> getOrders(
            LocalDateTime from, LocalDateTime to, List<OrderStatus> statuses, Pageable pageable
    );
}
