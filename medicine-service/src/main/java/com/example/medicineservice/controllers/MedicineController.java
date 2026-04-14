package com.example.medicineservice.controllers;

import com.example.medicineservice.client.UserServiceClient;
import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.MedicineAvailabilityDTO;
import com.example.medicineservice.dto.UserDTO;
import com.example.medicineservice.entities.MedicineType;
import com.example.medicineservice.exceptions.InsufficientStockException;
import com.example.medicineservice.exceptions.ResourceNotFoundException;
import com.example.medicineservice.requests.MedicineRequest;
import com.example.medicineservice.responses.MedicineResponse;
import com.example.medicineservice.services.MedicineService;
import com.example.medicineservice.services.StorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/medicines")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class MedicineController {

    private final MedicineService medicineService;
    private final UserServiceClient userServiceClient;
    private final StorageService storageService;

    // ==================== CREATE ====================

    /**
     * Create a new medicine without photo
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<MedicineResponse>> createMedicine(@Valid @RequestBody MedicineRequest request) {
        log.info("POST /api/v1/medicines - Creating new medicine");
        MedicineResponse response = medicineService.createMedicine(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Medicine created successfully"));
    }

    /**
     * Create a new medicine with photo (multipart/form-data)
     */
    @PostMapping(value = "/with-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MedicineResponse>> createMedicineWithPhoto(
            @RequestParam("name") String name,
            @RequestParam("medicineType") String medicineType,
            @RequestParam("price") BigDecimal price,
            @RequestParam("reference") String reference,
            @RequestParam("manufacturer") String manufacturer,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "isAvailable", required = false) Boolean isAvailable,
            @RequestParam(value = "stockQuantity", required = false, defaultValue = "0") Integer stockQuantity,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        log.info("POST /api/v1/medicines/with-photo - Creating new medicine with photo");

        // Handle photo upload if present
        String photoUrl = null;
        if (photo != null && !photo.isEmpty()) {
            try {
                photoUrl = storageService.store(photo);
                log.info("Photo uploaded successfully: {}", photoUrl);
            } catch (Exception e) {
                log.error("Failed to upload photo: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ApiResponse.error("Failed to upload photo: " + e.getMessage()));
            }
        }

        // Convert string to enum
        MedicineType type;
        try {
            type = MedicineType.valueOf(medicineType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid medicine type: " + medicineType));
        }

        // Build MedicineRequest
        MedicineRequest request = MedicineRequest.builder()
                .name(name)
                .medicineType(type)
                .price(price)
                .reference(reference)
                .manufacturer(manufacturer)
                .description(description)
                .isAvailable(isAvailable != null ? isAvailable : true)
                .stockQuantity(stockQuantity != null ? stockQuantity : 0)
                .photoUrl(photoUrl)
                .build();

        try {
            MedicineResponse response = medicineService.createMedicine(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(response, "Medicine created successfully with photo"));
        } catch (Exception e) {
            log.error("Failed to create medicine: {}", e.getMessage());

            // If medicine creation fails and photo was uploaded, delete the photo
            if (photoUrl != null) {
                storageService.delete(photoUrl);
            }

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to create medicine: " + e.getMessage()));
        }
    }

    // ==================== READ ====================

    /**
     * Get all medicines
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getAllMedicines() {
        log.info("GET /api/v1/medicines - Fetching all medicines");
        List<MedicineResponse> response = medicineService.getAllMedicines();
        return ResponseEntity.ok(ApiResponse.success(response, "Medicines fetched successfully"));
    }

    /**
     * Get medicine by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MedicineResponse>> getMedicineById(@PathVariable String id) {
        log.info("GET /api/v1/medicines/{} - Fetching medicine by ID", id);
        MedicineResponse response = medicineService.getMedicineById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine fetched successfully"));
    }

    /**
     * Get medicine by name
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<MedicineResponse>> getMedicineByName(@PathVariable String name) {
        log.info("GET /api/v1/medicines/name/{} - Fetching medicine by name", name);
        MedicineResponse response = medicineService.getMedicineByName(name);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine fetched successfully"));
    }

    /**
     * Get medicine by reference
     */
    @GetMapping("/reference/{reference}")
    public ResponseEntity<ApiResponse<MedicineResponse>> getMedicineByReference(@PathVariable String reference) {
        log.info("GET /api/v1/medicines/reference/{} - Fetching medicine by reference", reference);
        MedicineResponse response = medicineService.getMedicineByReference(reference);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine fetched successfully"));
    }

    /**
     * Get available medicines
     */
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getAvailableMedicines() {
        log.info("GET /api/v1/medicines/available - Fetching available medicines");
        List<MedicineResponse> response = medicineService.getAvailableMedicines();
        return ResponseEntity.ok(ApiResponse.success(response, "Available medicines fetched successfully"));
    }

    /**
     * Get medicines by type
     */
    @GetMapping("/type/{medicineType}")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getMedicinesByType(@PathVariable MedicineType medicineType) {
        log.info("GET /api/v1/medicines/type/{} - Fetching medicines by type", medicineType);
        List<MedicineResponse> response = medicineService.getMedicinesByType(medicineType);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicines by type fetched successfully"));
    }

    /**
     * Get medicines by manufacturer
     */
    @GetMapping("/manufacturer/{manufacturer}")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getMedicinesByManufacturer(@PathVariable String manufacturer) {
        log.info("GET /api/v1/medicines/manufacturer/{} - Fetching medicines by manufacturer", manufacturer);
        List<MedicineResponse> response = medicineService.getMedicinesByManufacturer(manufacturer);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicines by manufacturer fetched successfully"));
    }

    /**
     * Search medicines with filters
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> searchMedicines(
            @RequestParam(required = false) MedicineType medicineType,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String manufacturer,
            @RequestParam(required = false) Boolean isAvailable) {

        log.info("GET /api/v1/medicines/search - Searching medicines with filters");
        List<MedicineResponse> response = medicineService.searchMedicines(
                medicineType, minPrice, maxPrice, manufacturer, isAvailable
        );
        return ResponseEntity.ok(ApiResponse.success(response, "Medicines searched successfully"));
    }

    // ==================== UPDATE ====================

    /**
     * Update medicine completely
     */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<MedicineResponse>> updateMedicine(
            @PathVariable String id,
            @Valid @RequestBody MedicineRequest request) {

        log.info("PUT /api/v1/medicines/{} - Updating medicine", id);
        MedicineResponse response = medicineService.updateMedicine(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine updated successfully"));
    }

    /**
     * Update medicine with photo
     */
    @PutMapping(value = "/{id}/with-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MedicineResponse>> updateMedicineWithPhoto(
            @PathVariable String id,
            @RequestParam("name") String name,
            @RequestParam("medicineType") String medicineType,
            @RequestParam("price") BigDecimal price,
            @RequestParam("reference") String reference,
            @RequestParam("manufacturer") String manufacturer,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "isAvailable", required = false) Boolean isAvailable,
            @RequestParam(value = "stockQuantity", required = false) Integer stockQuantity,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        log.info("PUT /api/v1/medicines/{}/with-photo - Updating medicine with photo", id);

        // Get existing medicine to check if there's an old photo
        MedicineResponse existingMedicine = medicineService.getMedicineById(id);
        String oldPhotoUrl = existingMedicine.getPhotoUrl();

        // Handle photo upload if present
        String photoUrl = oldPhotoUrl;
        if (photo != null && !photo.isEmpty()) {
            try {
                photoUrl = storageService.store(photo);
                log.info("New photo uploaded successfully: {}", photoUrl);

                // Delete old photo if exists
                if (oldPhotoUrl != null) {
                    storageService.delete(oldPhotoUrl);
                }
            } catch (Exception e) {
                log.error("Failed to upload photo: {}", e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(ApiResponse.error("Failed to upload photo: " + e.getMessage()));
            }
        }

        // Convert string to enum
        MedicineType type;
        try {
            type = MedicineType.valueOf(medicineType.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Invalid medicine type: " + medicineType));
        }

        // Build MedicineRequest
        MedicineRequest request = MedicineRequest.builder()
                .name(name)
                .medicineType(type)
                .price(price)
                .reference(reference)
                .manufacturer(manufacturer)
                .description(description)
                .isAvailable(isAvailable != null ? isAvailable : existingMedicine.getIsAvailable())
                .stockQuantity(stockQuantity != null ? stockQuantity : existingMedicine.getStockQuantity())
                .photoUrl(photoUrl)
                .build();

        try {
            MedicineResponse response = medicineService.updateMedicine(id, request);
            return ResponseEntity.ok(ApiResponse.success(response, "Medicine updated successfully with photo"));
        } catch (Exception e) {
            log.error("Failed to update medicine: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to update medicine: " + e.getMessage()));
        }
    }

    /**
     * Update medicine availability only
     */
    @PatchMapping("/{id}/availability")
    public ResponseEntity<ApiResponse<MedicineResponse>> updateMedicineAvailability(
            @PathVariable String id,
            @RequestParam Boolean available) {

        log.info("PATCH /api/v1/medicines/{}/availability - Updating medicine availability to {}", id, available);
        MedicineResponse response = medicineService.updateMedicineAvailability(id, available);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine availability updated successfully"));
    }

    // ==================== DELETE ====================

    /**
     * Delete medicine by ID
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteMedicine(@PathVariable String id) {
        log.info("DELETE /api/v1/medicines/{} - Deleting medicine", id);

        // Get medicine to check if it has a photo to delete
        try {
            MedicineResponse medicine = medicineService.getMedicineById(id);
            if (medicine.getPhotoUrl() != null) {
                storageService.delete(medicine.getPhotoUrl());
                log.info("Deleted photo for medicine: {}", id);
            }
        } catch (Exception e) {
            log.warn("Could not delete photo for medicine {}: {}", id, e.getMessage());
        }

        medicineService.deleteMedicine(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Medicine deleted successfully")
                .timestamp(LocalDateTime.now())
                .build());
    }

    // ==================== COMMUNICATION WITH OTHER SERVICES ====================

    /**
     * Get medicine with its prescriptions (communication with achat-service)
     */
    @GetMapping("/{id}/with-prescriptions")
    public ResponseEntity<ApiResponse<MedicineAvailabilityDTO>> getMedicineWithPrescriptions(@PathVariable String id) {
        log.info("GET /api/v1/medicines/{}/with-prescriptions - Fetching medicine with prescriptions", id);
        MedicineAvailabilityDTO response = medicineService.getMedicineWithPurchases(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine with prescriptions fetched successfully"));
    }

    /**
     * Check if medicine is available
     */
    @GetMapping("/{id}/available")
    public ResponseEntity<ApiResponse<Boolean>> checkMedicineAvailability(@PathVariable String id) {
        log.info("GET /api/v1/medicines/{}/available - Checking availability", id);
        boolean available = medicineService.isMedicineAvailable(id);
        return ResponseEntity.ok(ApiResponse.success(available,
                available ? "Medicine is available" : "Medicine is out of stock"));
    }

    /**
     * Test user service communication
     */
    @GetMapping("/test/user/{userId}")
    public ResponseEntity<ApiResponse<UserDTO>> testUserService(@PathVariable String userId) {
        log.info("GET /api/v1/medicines/test/user/{} - Testing user service communication", userId);
        ApiResponse<UserDTO> response = medicineService.testUserService(userId);
        return ResponseEntity.ok(response);
    }

    // ==================== STATISTICS ====================

    /**
     * Get available medicines count
     */
    @GetMapping("/count/available")
    public ResponseEntity<ApiResponse<Long>> getAvailableMedicinesCount() {
        log.info("GET /api/v1/medicines/count/available - Counting available medicines");
        long count = medicineService.getAvailableMedicinesCount();
        return ResponseEntity.ok(ApiResponse.success(count, "Available medicines count fetched successfully"));
    }

    /**
     * Get medicines count by type
     */
    @GetMapping("/count/type/{medicineType}")
    public ResponseEntity<ApiResponse<Long>> getMedicinesCountByType(@PathVariable MedicineType medicineType) {
        log.info("GET /api/v1/medicines/count/type/{} - Counting medicines by type", medicineType);
        long count = medicineService.getMedicinesCountByType(medicineType);
        return ResponseEntity.ok(ApiResponse.success(count, "Medicines count by type fetched successfully"));
    }

    /**
     * Get total medicines count
     */
    @GetMapping("/count/total")
    public ResponseEntity<ApiResponse<Long>> getTotalMedicinesCount() {
        log.info("GET /api/v1/medicines/count/total - Counting total medicines");
        long count = medicineService.getTotalMedicinesCount();
        return ResponseEntity.ok(ApiResponse.success(count, "Total medicines count fetched successfully"));
    }

    /**
     * Check if medicine exists
     */
    @GetMapping("/exists/{id}")
    public ResponseEntity<ApiResponse<Boolean>> checkMedicineExists(@PathVariable String id) {
        log.info("GET /api/v1/medicines/exists/{} - Checking if medicine exists", id);
        boolean exists = medicineService.medicineExists(id);
        return ResponseEntity.ok(ApiResponse.success(exists, "Medicine existence check completed"));
    }
// Ajouter cette méthode dans MedicineController.java

    /**
     * Reduce medicine stock (called by achat-service when a purchase is made)
     */
    @PostMapping("/{id}/reduce-stock")
    public ResponseEntity<ApiResponse<Void>> reduceStock(
            @PathVariable String id,
            @RequestParam Integer quantity) {
        log.info("POST /api/v1/medicines/{}/reduce-stock - Reducing stock by {}", id, quantity);

        try {
            medicineService.reduceStock(id, quantity);
            return ResponseEntity.ok(ApiResponse.success(null, "Stock reduced successfully"));
        } catch (InsufficientStockException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Increase medicine stock (called when order is cancelled)
     */
    @PostMapping("/{id}/increase-stock")
    public ResponseEntity<ApiResponse<Void>> increaseStock(
            @PathVariable String id,
            @RequestParam Integer quantity) {
        log.info("POST /api/v1/medicines/{}/increase-stock - Increasing stock by {}", id, quantity);

        try {
            medicineService.increaseStock(id, quantity);
            return ResponseEntity.ok(ApiResponse.success(null, "Stock increased successfully"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    /**
     * Get all medicine types
     */
    @GetMapping("/types")
    public ResponseEntity<ApiResponse<MedicineType[]>> getAllMedicineTypes() {
        log.info("GET /api/v1/medicines/types - Fetching all medicine types");
        return ResponseEntity.ok(ApiResponse.success(MedicineType.values(), "Medicine types fetched successfully"));
    }
}