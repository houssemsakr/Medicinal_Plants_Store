package com.example.userservice.external.controllers;

import com.example.userservice.external.dtos.*;
import com.example.userservice.external.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    // ==================== ENDPOINTS D'AUTHENTIFICATION ====================

    /**
     * Login user
     */
    @PostMapping("/auth/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {
        log.info("POST /api/v1/users/auth/login - Login attempt for email: {}", loginRequest.getEmail());

        try {
            LoginResponse response = userService.login(loginRequest);
            return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid credentials"));
        }
    }

    /**
     * Send reset token to email
     */
    @PostMapping("/auth/send-token")
    public ResponseEntity<ApiResponse<String>> sendResetToken(@RequestParam String email) {
        log.info("POST /api/v1/users/auth/send-token - Sending reset token to: {}", email);

        try {
            userService.sendResetToken(email);
            return ResponseEntity.ok(
                    ApiResponse.success(null, "Reset token sent successfully to " + email)
            );
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Verify reset token
     */
    @PostMapping("/auth/verify-token")
    public ResponseEntity<ApiResponse<String>> verifyToken(@RequestBody VerifiedTokenRequest request) {
        log.info("POST /api/v1/users/auth/verify-token - Verifying token for email: {}", request.getEmail());

        try {
            userService.verifyToken(request);
            return ResponseEntity.ok(
                    ApiResponse.success(null, "Token verified successfully")
            );
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Reset password
     */
    @PostMapping("/auth/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@RequestBody ResetPasswordRequest request) {
        log.info("POST /api/v1/users/auth/reset-password - Resetting password for email: {}", request.getEmail());

        try {
            userService.resetPassword(request);
            return ResponseEntity.ok(
                    ApiResponse.success(null, "Password reset successfully")
            );
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== ENDPOINTS DE GESTION DES UTILISATEURS ====================

    /**
     * Create new user
     */
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(
            @Valid @RequestBody UserRequestDTO request) {
        log.info("POST /api/v1/users - Creating new user with username: {}", request.getUsername());

        try {
            UserResponseDTO response = userService.createUser(request);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success(response, "User created successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all users
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDTO>>> getAllUsers() {
        log.info("GET /api/v1/users - Fetching all users");

        try {
            List<UserResponseDTO> response = userService.getAllUsers();
            return ResponseEntity.ok(ApiResponse.success(response, "Users fetched successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable String id) {
        log.info("GET /api/v1/users/{} - Fetching user by ID", id);

        try {
            UserResponseDTO response = userService.getUserById(id);
            return ResponseEntity.ok(ApiResponse.success(response, "User fetched successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get user by username
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByUsername(@PathVariable String username) {
        log.info("GET /api/v1/users/username/{} - Fetching user by username", username);

        try {
            UserResponseDTO response = userService.getUserByUsername(username);
            return ResponseEntity.ok(ApiResponse.success(response, "User fetched successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get user by email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUserByEmail(@PathVariable String email) {
        log.info("GET /api/v1/users/email/{} - Fetching user by email", email);

        try {
            UserResponseDTO response = userService.getUserByEmail(email);
            return ResponseEntity.ok(ApiResponse.success(response, "User fetched successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update user
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserRequestDTO request) {
        log.info("PUT /api/v1/users/{} - Updating user", id);

        try {
            UserResponseDTO response = userService.updateUser(id, request);
            return ResponseEntity.ok(ApiResponse.success(response, "User updated successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete user
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id) {
        log.info("DELETE /api/v1/users/{} - Deleting user", id);

        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(ApiResponse.error(e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get total users count
     */
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getTotalUsersCount() {
        log.info("GET /api/v1/users/count - Getting total users count");

        try {
            long count = userService.getTotalUsersCount();
            return ResponseEntity.ok(ApiResponse.success(count, "Total users count fetched successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Check if user exists
     */
    @GetMapping("/exists/{id}")
    public ResponseEntity<ApiResponse<Boolean>> checkUserExists(@PathVariable String id) {
        log.info("GET /api/v1/users/exists/{} - Checking if user exists", id);

        try {
            boolean exists = userService.userExists(id);
            return ResponseEntity.ok(ApiResponse.success(exists, "User existence check completed"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}