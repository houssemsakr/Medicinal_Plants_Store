package com.example.achatservice.client;

import com.example.achatservice.dto.ApiResponse;
import com.example.achatservice.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url = "${user.service.url:http://localhost:8081}")
public interface UserServiceClient {

    @GetMapping("/api/v1/users/{id}")
    ApiResponse<UserDTO> getUserById(@PathVariable("id") String id);
}