package com.example.demo.service.impl;

import com.example.demo.client.UserClient;
import com.example.demo.dto.UserDto;
import com.example.demo.dto.order.OrderCreateDto;
import com.example.demo.dto.order.OrderRequestDto;
import com.example.demo.dto.order.OrderResponseDto;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.OrderService;
import com.example.demo.specification.OrderSpecification;
import com.example.demo.utils.OrderMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserClient userClient;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository, UserClient userClient, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.userClient = userClient;
        this.orderMapper = orderMapper;
    }

    @Override
    public Page<OrderResponseDto> getOrders(
            LocalDateTime from,
            LocalDateTime to,
            OrderStatus status,
            Pageable pageable
    ) {

        Specification<Order> spec = Specification.allOf(
                OrderSpecification.notDeleted(),
                OrderSpecification.createdBetween(from, to),
                OrderSpecification.hasStatuses(status)
        );

        Page<Order> orders = orderRepository.findAll(spec, pageable);

        return orders.map(order -> {
            OrderResponseDto dto = orderMapper.toDto(order);
            dto.setUser(getUser(order.getUserId()));
            return dto;
        });
    }

    @Override
    public OrderResponseDto getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Order not found"));

        OrderResponseDto orderResponseDto = orderMapper.toDto(order);

        orderResponseDto.setUser(getUser(order.getUserId()));

        return  orderResponseDto;
    }

    @Override
    public OrderResponseDto createOrder(OrderCreateDto orderCreateDto) {
        Order order = orderMapper.toEntity(orderCreateDto);
        order = orderRepository.save(order);

        OrderResponseDto orderResponseDto = orderMapper.toDto(order);
        orderResponseDto.setUser(getUser(order.getUserId()));

        return  orderResponseDto;
    }

    @Override
    @Transactional
    public OrderResponseDto updateOrder(Long id, OrderRequestDto orderRequestDto) {
        Order order = orderRepository.findById(id).orElseThrow(()->new NotFoundException("Order not found"));

        if (orderRequestDto.getStatus() != null) order.setStatus(orderRequestDto.getStatus());
        if (orderRequestDto.getTotalPrice() != null) order.setTotalPrice(orderRequestDto.getTotalPrice());

        order = orderRepository.save(order);

        OrderResponseDto orderResponseDto = orderMapper.toDto(order);
        orderResponseDto.setUser(getUser(order.getUserId()));

        return orderResponseDto;
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackUser")
    public UserDto getUser(Long userId) {
        return userClient.getUserById(userId);
    }

    public UserDto fallbackUser(Long userId, Throwable ex) {
        return UserDto.builder()
                .id(userId)
                .email("unknown")
                .build();
    }

}
