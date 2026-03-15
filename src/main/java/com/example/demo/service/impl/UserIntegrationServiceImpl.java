package com.example.demo.service.impl;

import com.example.demo.client.UserClient;
import com.example.demo.dto.UserDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserIntegrationServiceImpl {

    private final UserClient userClient;

    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackUser")
    public UserDto getUser(Long id) {
        return userClient.getUserById(id);
    }

    public UserDto fallbackUser(Long id, Throwable t) {
        log.warn("User Service is down. Using fallback for user {}. Reason: {}", id, t.getMessage());
        UserDto fallbackUser = new UserDto();
        fallbackUser.setId(id);
        fallbackUser.setEmail("unknown");
        return fallbackUser;
    }
}