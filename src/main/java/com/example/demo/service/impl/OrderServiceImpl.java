package com.example.demo.service.impl;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.OrderService;
import com.example.demo.specification.OrderSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public Page<Order> getOrders(
            LocalDateTime from,
            LocalDateTime to,
            List<OrderStatus> statuses,
            Pageable pageable
    ) {

        Specification<Order> spec = Specification.allOf(
                OrderSpecification.notDeleted(),
                OrderSpecification.createdBetween(from, to),
                OrderSpecification.hasStatuses(statuses)
        );

        return orderRepository.findAll(spec, pageable);
    }


}
