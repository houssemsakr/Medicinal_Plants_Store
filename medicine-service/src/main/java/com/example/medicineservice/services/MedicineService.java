package com.example.medicineservice.services;

import com.example.medicineservice.client.AchatServiceClient;
import com.example.medicineservice.client.UserServiceClient;
import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.AchatDTO;
import com.example.medicineservice.dto.MedicineAvailabilityDTO;
import com.example.medicineservice.dto.UserDTO;
import com.example.medicineservice.entities.Medicine;
import com.example.medicineservice.entities.MedicineType;
import com.example.medicineservice.exceptions.DuplicateResourceException;
import com.example.medicineservice.exceptions.InsufficientStockException;
import com.example.medicineservice.exceptions.ResourceNotFoundException;
import com.example.medicineservice.repositories.MedicineRepository;
import com.example.medicineservice.requests.MedicineRequest;
import com.example.medicineservice.responses.MedicineResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final AchatServiceClient achatServiceClient;
    private final UserServiceClient userServiceClient;
    private final StorageService storageService;

    /**
     * Convert Medicine entity to MedicineResponse DTO
     */
    private MedicineResponse convertToResponse(Medicine medicine) {
        MedicineResponse response = new MedicineResponse();
        BeanUtils.copyProperties(medicine, response);
        response.setMedicineType(medicine.getMedicineType());
        return response;
    }

    /**
     * Convert MedicineRequest DTO to Medicine entity
     */
    private Medicine convertToEntity(MedicineRequest request) {
        Medicine medicine = new Medicine();
        BeanUtils.copyProperties(request, medicine);
        medicine.setMedicineType(request.getMedicineType());

        // Set default stock quantity if not provided
        if (request.getStockQuantity() == null) {
            medicine.setStockQuantity(0);
        }

        // Set availability based on stock
        medicine.setIsAvailable(medicine.getStockQuantity() > 0);

        return medicine;
    }

    // ==================== CRUD OPERATIONS ====================

    /**
     * CREATE - Create a new medicine (ADMIN only)
     */
    @PreAuthorize("hasRole('ADMIN')")
    public MedicineResponse createMedicine(MedicineRequest request) {
        log.info("Creating new medicine with name: {}", request.getName());

        // Check if medicine name already exists
        if (medicineRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Medicine with name " + request.getName() + " already exists"
            );
        }

        // Check if reference already exists
        if (medicineRepository.existsByReference(request.getReference())) {
            throw new DuplicateResourceException(
                    "Medicine with reference " + request.getReference() + " already exists"
            );
        }

        // Convert request to entity and save
        Medicine medicine = convertToEntity(request);
        Medicine savedMedicine = medicineRepository.save(medicine);
        log.info("Medicine created successfully with ID: {}", savedMedicine.getId());

        return convertToResponse(savedMedicine);
    }

    /**
     * READ - Get medicine by ID (Public)
     */
    public MedicineResponse getMedicineById(String id) {
        log.info("Fetching medicine with ID: {}", id);

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        return convertToResponse(medicine);
    }

    /**
     * READ - Get medicine by name (Public)
     */
    public MedicineResponse getMedicineByName(String name) {
        log.info("Fetching medicine with name: {}", name);

        Medicine medicine = medicineRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with name: " + name));

        return convertToResponse(medicine);
    }

    /**
     * READ - Get medicine by reference (Public)
     */
    public MedicineResponse getMedicineByReference(String reference) {
        log.info("Fetching medicine with reference: {}", reference);

        Medicine medicine = medicineRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with reference: " + reference));

        return convertToResponse(medicine);
    }

    /**
     * READ - Get all medicines (Public)
     */
    public List<MedicineResponse> getAllMedicines() {
        log.info("Fetching all medicines");

        return medicineRepository.findAll().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get available medicines (in stock) (Public)
     */
    public List<MedicineResponse> getAvailableMedicines() {
        log.info("Fetching available medicines");

        return medicineRepository.findByIsAvailable(true).stream()
                .filter(medicine -> medicine.getStockQuantity() > 0)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get medicines by type (Public)
     */
    public List<MedicineResponse> getMedicinesByType(MedicineType medicineType) {
        log.info("Fetching medicines by type: {}", medicineType);

        return medicineRepository.findByMedicineType(medicineType).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get medicines by manufacturer (Public)
     */
    public List<MedicineResponse> getMedicinesByManufacturer(String manufacturer) {
        log.info("Fetching medicines by manufacturer: {}", manufacturer);

        return medicineRepository.findByManufacturer(manufacturer).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Search medicines with filters (Public)
     */
    public List<MedicineResponse> searchMedicines(
            MedicineType medicineType,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String manufacturer,
            Boolean isAvailable) {

        log.info("Searching medicines with filters - type: {}, price: {}-{}, manufacturer: {}, available: {}",
                medicineType, minPrice, maxPrice, manufacturer, isAvailable);

        return medicineRepository.searchMedicines(medicineType, minPrice, maxPrice, manufacturer, isAvailable)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * UPDATE - Update medicine completely (ADMIN only)
     */
    @PreAuthorize("hasRole('ADMIN')")
    public MedicineResponse updateMedicine(String id, MedicineRequest request) {
        log.info("Updating medicine with ID: {}", id);

        // Find existing medicine
        Medicine existingMedicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        // Check if new name already exists (excluding current medicine)
        if (!existingMedicine.getName().equals(request.getName()) &&
                medicineRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new DuplicateResourceException(
                    "Another medicine with name " + request.getName() + " already exists"
            );
        }

        // Check if new reference already exists (excluding current medicine)
        if (!existingMedicine.getReference().equals(request.getReference()) &&
                medicineRepository.existsByReferenceAndIdNot(request.getReference(), id)) {
            throw new DuplicateResourceException(
                    "Another medicine with reference " + request.getReference() + " already exists"
            );
        }

        // Handle photo deletion if photoUrl is being changed
        if (request.getPhotoUrl() != null && existingMedicine.getPhotoUrl() != null &&
                !request.getPhotoUrl().equals(existingMedicine.getPhotoUrl())) {
            storageService.delete(existingMedicine.getPhotoUrl());
        }

        // Update fields
        existingMedicine.setName(request.getName());
        existingMedicine.setMedicineType(request.getMedicineType());
        existingMedicine.setDescription(request.getDescription());
        existingMedicine.setPrice(request.getPrice());
        existingMedicine.setReference(request.getReference());
        existingMedicine.setManufacturer(request.getManufacturer());

        if (request.getStockQuantity() != null) {
            existingMedicine.setStockQuantity(request.getStockQuantity());
            existingMedicine.setIsAvailable(request.getStockQuantity() > 0);
        }

        if (request.getIsAvailable() != null) {
            existingMedicine.setIsAvailable(request.getIsAvailable());
        }

        if (request.getPhotoUrl() != null) {
            existingMedicine.setPhotoUrl(request.getPhotoUrl());
        }

        // Save updated medicine
        Medicine updatedMedicine = medicineRepository.save(existingMedicine);
        log.info("Medicine updated successfully: {}", id);

        return convertToResponse(updatedMedicine);
    }

    /**
     * UPDATE - Update medicine availability only (ADMIN only)
     */
    @PreAuthorize("hasRole('ADMIN')")
    public MedicineResponse updateMedicineAvailability(String id, Boolean isAvailable) {
        log.info("Updating availability of medicine {} to {}", id, isAvailable);

        // Find existing medicine
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        // Update availability
        medicine.setIsAvailable(isAvailable);
        Medicine updatedMedicine = medicineRepository.save(medicine);

        return convertToResponse(updatedMedicine);
    }

    /**
     * UPDATE - Update medicine stock (ADMIN only)
     */
    @PreAuthorize("hasRole('ADMIN')")
    public MedicineResponse updateMedicineStock(String id, int newStockQuantity) {
        log.info("Updating stock of medicine {} to {}", id, newStockQuantity);

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        medicine.setStockQuantity(newStockQuantity);
        medicine.setIsAvailable(newStockQuantity > 0);

        Medicine updatedMedicine = medicineRepository.save(medicine);
        log.info("Stock updated successfully for medicine: {}", id);

        return convertToResponse(updatedMedicine);
    }

    /**
     * REDUCE STOCK - Called by Achat Service when a purchase is made
     */
    public void reduceStock(String medicineId, int quantity) {
        log.info("Reducing stock for medicine: {} by {}", medicineId, quantity);

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + medicineId));

        if (!medicine.hasEnoughStock(quantity)) {
            throw new InsufficientStockException(
                    "Insufficient stock for medicine: " + medicine.getName() +
                            ". Available: " + medicine.getStockQuantity() + ", Requested: " + quantity
            );
        }

        medicine.reduceStock(quantity);
        medicineRepository.save(medicine);

        log.info("Stock updated. New quantity: {}", medicine.getStockQuantity());
    }

    /**
     * INCREASE STOCK - Called when an order is cancelled or returned
     */
    public void increaseStock(String medicineId, int quantity) {
        log.info("Increasing stock for medicine: {} by {}", medicineId, quantity);

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + medicineId));

        medicine.increaseStock(quantity);
        medicineRepository.save(medicine);

        log.info("Stock increased. New quantity: {}", medicine.getStockQuantity());
    }

    /**
     * DELETE - Delete medicine by ID (ADMIN only)
     */
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteMedicine(String id) {
        log.info("Deleting medicine with ID: {}", id);

        // Check if medicine exists
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        // Delete associated photo if exists
        if (medicine.getPhotoUrl() != null) {
            storageService.delete(medicine.getPhotoUrl());
            log.info("Deleted photo for medicine: {}", id);
        }

        // Delete medicine
        medicineRepository.deleteById(id);
        log.info("Medicine deleted successfully: {}", id);
    }

    // ==================== STOCK MANAGEMENT ====================

    /**
     * Check if medicine is in stock and has sufficient quantity
     */
    public boolean isMedicineAvailable(String id) {
        log.info("Checking if medicine {} is available", id);

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        return medicine.getIsAvailable() && medicine.getStockQuantity() > 0;
    }

    /**
     * Check if medicine has enough stock for requested quantity
     */
    public boolean hasEnoughStock(String id, int requestedQuantity) {
        log.info("Checking if medicine {} has enough stock for quantity: {}", id, requestedQuantity);

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        return medicine.hasEnoughStock(requestedQuantity);
    }

    /**
     * Get current stock quantity
     */
    public int getStockQuantity(String id) {
        log.info("Getting stock quantity for medicine: {}", id);

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        return medicine.getStockQuantity();
    }

    /**
     * Get low stock medicines (below threshold)
     */
    @PreAuthorize("hasRole('ADMIN')")
    public List<MedicineResponse> getLowStockMedicines(int threshold) {
        log.info("Fetching medicines with stock below threshold: {}", threshold);

        return medicineRepository.findLowStockMedicines(threshold).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==================== COMMUNICATION WITH OTHER SERVICES ====================

    /**
     * READ - Get medicine with its purchase history (communication with achat-service)
     */
    @CircuitBreaker(name = "achatService", fallbackMethod = "fallbackGetMedicineWithPurchases")
    public MedicineAvailabilityDTO getMedicineWithPurchases(String id) {
        log.info("Fetching medicine with purchase history for ID: {}", id);

        // Get medicine details
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        // Call achat-service to get purchase history for this medicine
        ApiResponse<List<AchatDTO>> purchasesResponse = achatServiceClient.getPurchasesByMedicineId(id);

        List<AchatDTO> purchases = purchasesResponse != null && purchasesResponse.isSuccess()
                ? purchasesResponse.getData()
                : List.of();

        // Calculate statistics
        int totalQuantitySold = purchases.stream()
                .filter(p -> "DELIVERED".equals(p.getPurchaseStatus()))
                .mapToInt(AchatDTO::getQuantity)
                .sum();

        BigDecimal totalRevenue = purchases.stream()
                .filter(p -> "DELIVERED".equals(p.getPurchaseStatus()))
                .map(AchatDTO::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return MedicineAvailabilityDTO.builder()
                .medicine(convertToResponse(medicine))
                .purchases(purchases)
                .totalPurchasesCount(purchases != null ? purchases.size() : 0)
                .totalQuantitySold(totalQuantitySold)
                .totalRevenue(totalRevenue)
                .message("Medicine details with purchase history fetched successfully")
                .build();
    }

    /**
     * Fallback method for getMedicineWithPurchases when achat-service is unavailable
     */
    public MedicineAvailabilityDTO fallbackGetMedicineWithPurchases(String id, Throwable t) {
        log.error("Fallback: Unable to fetch purchase history for medicine: {} - Error: {}", id, t.getMessage());

        // Get medicine details only (without purchase history)
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + id));

        return MedicineAvailabilityDTO.builder()
                .medicine(convertToResponse(medicine))
                .purchases(List.of())
                .totalPurchasesCount(0)
                .totalQuantitySold(0)
                .totalRevenue(BigDecimal.ZERO)
                .message("Purchase history service temporarily unavailable. Showing medicine details only.")
                .build();
    }

    /**
     * Check if user has purchased a specific medicine
     */
    @CircuitBreaker(name = "achatService", fallbackMethod = "fallbackHasUserPurchasedMedicine")
    public boolean hasUserPurchasedMedicine(String userId, String medicineId) {
        log.info("Checking if user {} has purchased medicine {}", userId, medicineId);

        ApiResponse<Boolean> response = achatServiceClient.hasUserPurchasedMedicine(userId, medicineId);

        return response != null && response.isSuccess() && Boolean.TRUE.equals(response.getData());
    }

    /**
     * Fallback for hasUserPurchasedMedicine
     */
    public boolean fallbackHasUserPurchasedMedicine(String userId, String medicineId, Throwable t) {
        log.error("Fallback: Unable to check if user purchased medicine - Error: {}", t.getMessage());
        return false;
    }

    /**
     * Test communication with user-service
     */
    @CircuitBreaker(name = "userService", fallbackMethod = "fallbackTestUserService")
    public ApiResponse<UserDTO> testUserService(String userId) {
        log.info("Testing user-service communication for userId: {}", userId);
        return userServiceClient.getUserById(userId);
    }

    /**
     * Fallback for testUserService
     */
    public ApiResponse<UserDTO> fallbackTestUserService(String userId, Throwable t) {
        log.error("Fallback: Unable to reach user-service for userId: {} - Error: {}", userId, t.getMessage());

        UserDTO fallbackUser = UserDTO.builder()
                .id(userId)
                .username("Service Indisponible")
                .email("unknown@error.com")
                .firstName("Service")
                .lastName("Indisponible")
                .phoneNumber("N/A")
                .build();

        return ApiResponse.<UserDTO>builder()
                .success(false)
                .message("User service is unavailable")
                .data(fallbackUser)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // ==================== STATISTICS ====================

    /**
     * Count available medicines (in stock)
     */
    public long getAvailableMedicinesCount() {
        log.info("Counting available medicines");
        return medicineRepository.countAvailableMedicines();
    }

    /**
     * Count medicines by type
     */
    public long getMedicinesCountByType(MedicineType medicineType) {
        log.info("Counting medicines by type: {}", medicineType);
        return medicineRepository.countByMedicineType(medicineType);
    }

    /**
     * Check if medicine exists
     */
    public boolean medicineExists(String id) {
        return medicineRepository.existsById(id);
    }

    /**
     * Get total medicines count
     */
    public long getTotalMedicinesCount() {
        return medicineRepository.count();
    }

    /**
     * Get all medicine types
     */
    public MedicineType[] getAllMedicineTypes() {
        return MedicineType.values();
    }
}