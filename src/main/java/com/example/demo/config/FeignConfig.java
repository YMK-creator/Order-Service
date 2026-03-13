package com.example.demo.config;

import com.example.demo.service.impl.KeycloakTokenService;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor requestInterceptor(KeycloakTokenService tokenService) {

        return requestTemplate -> {

            String token = tokenService.getAccessToken();

            requestTemplate.header(
                    "Authorization",
                    "Bearer " + token
            );
        };
    }
}
