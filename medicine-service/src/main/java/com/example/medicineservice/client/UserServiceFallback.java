package com.example.medicineservice.client;

import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class UserServiceFallback implements UserServiceClient {

    @Override
    public ApiResponse<UserDTO> getUserById(String id) {
        log.error("Fallback: User service is unavailable for userId: {}", id);

        UserDTO fallbackUser = UserDTO.builder()
                .id(id)
                .username("Service Indisponible")
                .email("unknown@error.com")
                .firstName("Service")
                .lastName("Indisponible")
                .phoneNumber("N/A")
                .build();

        return ApiResponse.<UserDTO>builder()
                .success(false)
                .message("User service is currently unavailable")
                .data(fallbackUser)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiResponse<Boolean> userExists(String id) {
        log.error("Fallback: User service is unavailable for checking user: {}", id);
        return ApiResponse.<Boolean>builder()
                .success(false)
                .message("User service is currently unavailable")
                .data(false)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiResponse<UserDTO> getUserByEmail(String email) {
        log.error("Fallback: User service is unavailable for email: {}", email);

        UserDTO fallbackUser = UserDTO.builder()
                .id("unknown")
                .username("Service Indisponible")
                .email(email)
                .firstName("Service")
                .lastName("Indisponible")
                .phoneNumber("N/A")
                .build();

        return ApiResponse.<UserDTO>builder()
                .success(false)
                .message("User service is currently unavailable")
                .data(fallbackUser)
                .timestamp(LocalDateTime.now())
                .build();
    }
}