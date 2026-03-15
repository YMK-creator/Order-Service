package com.example.demo.integration;

import com.example.demo.dto.order.OrderCreateDto;
import com.example.demo.dto.order.OrderResponseDto;
import com.example.demo.model.OrderStatus;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.impl.KeycloakTokenService;
import com.example.demo.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@Testcontainers
@SpringBootTest
class OrderServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("DB_URL", postgres::getJdbcUrl);
        registry.add("DB_USERNAME", postgres::getUsername);
        registry.add("DB_PASSWORD", postgres::getPassword);
        registry.add("DB_DRIVER", () -> "org.postgresql.Driver");
        registry.add("user.service.url", () -> "http://localhost:9561");
    }

    @Autowired
    private OrderServiceImpl orderService;

    @Autowired
    private OrderRepository orderRepository;

    private static WireMockServer wireMockServer;

    @MockitoBean
    private KeycloakTokenService keycloakTokenService;


    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(WireMockConfiguration.options().port(9561));
        wireMockServer.start();
    }

    @AfterAll
    static void stopWireMock() {
        if (wireMockServer != null) wireMockServer.stop();
    }

    @BeforeEach
    void setup() {
        orderRepository.deleteAll();
        wireMockServer.resetAll();

        when(keycloakTokenService.getAccessToken()).thenReturn("fake-jwt-token");}

    @Test
    void testCreateAndGetOrder() {
        // Настраиваем WireMock для ответа /users/1
        wireMockServer.stubFor(get(urlEqualTo("/users/1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":1,\"email\":\"user@test.com\"}")));

        // Создаём заказ
        OrderCreateDto createDto = new OrderCreateDto();
        createDto.setUserId(1L);
        createDto.setTotalPrice(BigDecimal.valueOf(123.45));
        createDto.setStatus(OrderStatus.NEW);

        OrderResponseDto created = orderService.createOrder(createDto);

        assertNotNull(created.getId());
        assertEquals(1L, created.getUser().getId());
        assertEquals("user@test.com", created.getUser().getEmail());

        // Проверяем getOrderById
        OrderResponseDto fetched = orderService.getOrderById(created.getId());
        assertEquals(created.getId(), fetched.getId());
        assertEquals("user@test.com", fetched.getUser().getEmail());
    }

    @Test
    void testCircuitBreakerFallback() {
        wireMockServer.stubFor(get(urlEqualTo("/users/2"))
                .willReturn(aResponse().withStatus(500)));

        OrderCreateDto createDto = new OrderCreateDto();
        createDto.setUserId(2L);
        createDto.setTotalPrice(BigDecimal.valueOf(50));
        createDto.setStatus(OrderStatus.NEW);

        OrderResponseDto created = orderService.createOrder(createDto);

        assertEquals(2L, created.getUser().getId());
        assertEquals("unknown", created.getUser().getEmail());
    }
}