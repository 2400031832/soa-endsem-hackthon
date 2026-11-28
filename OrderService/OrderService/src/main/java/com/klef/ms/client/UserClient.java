package com.klef.ms.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.configuration.FeignConfig;
import com.klef.ms.dto.UserResponse;

// name must match spring.application.name of auth-service
@FeignClient(name = "auth-service", configuration = FeignConfig.class)
public interface UserClient
{
	@GetMapping("/api/auth/users/{id}")
	UserResponse getUserById(@PathVariable("id") Long id);

}
