package com.example.medicineservice.client;

import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${user.service.url:http://localhost:8081}", fallback = UserServiceFallback.class)
public interface UserServiceClient {

    @GetMapping("/api/v1/users/{id}")
    ApiResponse<UserDTO> getUserById(@PathVariable("id") String id);

    @GetMapping("/api/v1/users/exists/{id}")
    ApiResponse<Boolean> userExists(@PathVariable("id") String id);

    @GetMapping("/api/v1/users/email/{email}")
    ApiResponse<UserDTO> getUserByEmail(@PathVariable("email") String email);
}