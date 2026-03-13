package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories
@EnableFeignClients(basePackages = "com.example.demo.client")
public class OrderServApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServApplication.class, args);
	}

}
