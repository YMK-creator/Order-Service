package com.example.demo.client;

import com.example.demo.config.FeignConfig;
import com.example.demo.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${user.service.url}", configuration = FeignConfig.class)
public interface UserClient {

    @GetMapping("/users/{email}")
    UserDto getUserByEmail(@PathVariable String email);

    @GetMapping("/users/{id}")
    UserDto getUserById(@PathVariable Long id);
}
