package com.example.demo;

import com.example.demo.dto.UserDto;
import com.example.demo.dto.order.OrderCreateDto;
import com.example.demo.dto.order.OrderRequestDto;
import com.example.demo.dto.order.OrderResponseDto;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.impl.OrderServiceImpl;
import com.example.demo.service.impl.UserIntegrationServiceImpl;
import com.example.demo.utils.OrderMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceImplTest {

    @InjectMocks
    private OrderServiceImpl orderService;

    @Mock
    private OrderRepository orderRepository;

    // Заменили UserClient на наш новый адаптер
    @Mock
    private UserIntegrationServiceImpl userIntegrationService;

    @Mock
    private OrderMapper orderMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        Order order = new Order();
        order.setId(1L);
        order.setUserId(100L);

        Page<Order> page = new PageImpl<>(List.of(order));

        when(orderRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        OrderResponseDto dto = new OrderResponseDto();
        dto.setId(1L);
        when(orderMapper.toDto(order)).thenReturn(dto);

        UserDto user = UserDto.builder().id(100L).email("test@example.com").build();
        // Используем мок адаптера
        when(userIntegrationService.getUser(100L)).thenReturn(user);

        Page<OrderResponseDto> result = orderService.getOrders(
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now(),
                OrderStatus.NEW,
                pageable
        );

        assertEquals(1, result.getTotalElements());
        assertEquals(user, result.getContent().get(0).getUser());
        verify(orderRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void testGetOrderById_Found() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(100L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        OrderResponseDto dto = new OrderResponseDto();
        when(orderMapper.toDto(order)).thenReturn(dto);

        UserDto user = UserDto.builder().id(100L).email("user@test.com").build();
        // Используем мок адаптера
        when(userIntegrationService.getUser(100L)).thenReturn(user);

        OrderResponseDto result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(user, result.getUser());
    }

    @Test
    void testGetOrderById_NotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> orderService.getOrderById(1L));
    }

    @Test
    void testCreateOrder() {
        OrderCreateDto createDto = new OrderCreateDto();
        Order order = new Order();
        order.setId(1L);
        order.setUserId(100L);

        when(orderMapper.toEntity(createDto)).thenReturn(order);
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponseDto dto = new OrderResponseDto();
        when(orderMapper.toDto(order)).thenReturn(dto);

        UserDto user = UserDto.builder().id(100L).email("test@test.com").build();
        // Используем мок адаптера
        when(userIntegrationService.getUser(100L)).thenReturn(user);

        OrderResponseDto result = orderService.createOrder(createDto);

        assertNotNull(result);
        assertEquals(user, result.getUser());
        verify(orderRepository).save(order);
    }

    @Test
    void testUpdateOrder_Found() {
        OrderRequestDto requestDto = new OrderRequestDto();
        requestDto.setStatus(OrderStatus.CANCELED);
        requestDto.setTotalPrice(BigDecimal.valueOf(200.0));

        Order order = new Order();
        order.setId(1L);
        order.setUserId(100L);
        order.setStatus(OrderStatus.NEW);
        order.setTotalPrice(BigDecimal.valueOf(100.0));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponseDto dto = new OrderResponseDto();
        when(orderMapper.toDto(order)).thenReturn(dto);

        UserDto user = UserDto.builder().id(100L).email("user@test.com").build();
        // Используем мок адаптера
        when(userIntegrationService.getUser(100L)).thenReturn(user);

        OrderResponseDto result = orderService.updateOrder(1L, requestDto);

        assertEquals(dto, result);
        assertEquals(OrderStatus.CANCELED, order.getStatus());
        assertEquals(BigDecimal.valueOf(200.0), order.getTotalPrice());
        assertEquals(user, result.getUser());
    }

    @Test
    void testUpdateOrder_NotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> orderService.updateOrder(1L, new OrderRequestDto()));
    }

    @Test
    void testDeleteOrder() {
        orderService.deleteOrder(1L);
        verify(orderRepository).deleteById(1L);
    }

}