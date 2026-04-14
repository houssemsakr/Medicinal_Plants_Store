package com.example.achatservice.services;

import com.example.achatservice.client.MedicineServiceClient;
import com.example.achatservice.client.UserServiceClient;
import com.example.achatservice.dto.*;
import com.example.achatservice.entities.Achat;
import com.example.achatservice.enums.AchatStatus;
import com.example.achatservice.exceptions.ResourceNotFoundException;
import com.example.achatservice.repositories.AchatRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AchatService {

    private final AchatRepository achatRepository;
    private final MedicineServiceClient medicineServiceClient;
    private final UserServiceClient userServiceClient;

    /**
     * Convert Achat entity to AchatResponse DTO
     */
    private AchatResponse convertToResponse(Achat achat) {
        AchatResponse response = new AchatResponse();
        BeanUtils.copyProperties(achat, response);
        return response;
    }

    /**
     * Generate unique order number
     */
    private String generateOrderNumber() {
        return "ORD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // ==================== CRUD OPERATIONS ====================



    @CircuitBreaker(name = "medicineService", fallbackMethod = "fallbackCreateAchat")
    public AchatResponse createAchat(AchatRequest request) {
        log.info("Creating new purchase order for medicine: {}, user: {}",
                request.getMedicineId(), request.getUserId());

        // Verify user exists via user-service
        ApiResponse<UserDTO> userResponse = userServiceClient.getUserById(request.getUserId());

        if (userResponse == null || !userResponse.isSuccess() || userResponse.getData() == null) {
            throw new RuntimeException("User not found or service unavailable");
        }

        // Verify medicine exists and is available via medicine-service
        ApiResponse<MedicineResponse> medicineResponse = medicineServiceClient.getMedicineById(request.getMedicineId());

        if (medicineResponse == null || !medicineResponse.isSuccess() || medicineResponse.getData() == null) {
            throw new RuntimeException("Medicine not found or service unavailable");
        }

        MedicineResponse medicine = medicineResponse.getData();

        // Check availability
        ApiResponse<Boolean> availabilityCheck = medicineServiceClient.checkMedicineAvailability(request.getMedicineId());
        if (availabilityCheck != null && availabilityCheck.getData() != null && !availabilityCheck.getData()) {
            throw new RuntimeException("Medicine is currently out of stock");
        }

        // Verify medicine price consistency
        if (medicine.getPrice().compareTo(request.getUnitPrice()) != 0) {
            log.warn("Price mismatch: Stored price {}, Request price {}", medicine.getPrice(), request.getUnitPrice());
            request.setUnitPrice(medicine.getPrice());
        }

        // Calculate total price
        BigDecimal totalPrice = request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        // CORRECTION: Reduce stock in medicine-service BEFORE creating the order
        try {
            medicineServiceClient.reduceStock(request.getMedicineId(), request.getQuantity());
            log.info("Stock reduced successfully for medicine: {}", request.getMedicineId());
        } catch (Exception e) {
            log.error("Failed to reduce stock: {}", e.getMessage());
            throw new RuntimeException("Insufficient stock: " + e.getMessage());
        }

        // Create achat entity
        Achat achat = Achat.builder()
                .userId(request.getUserId())
                .medicineId(request.getMedicineId())
                .medicineName(medicine.getName())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .totalPrice(totalPrice)
                .purchaseDate(LocalDate.now())
                .purchaseStatus(AchatStatus.PENDING)
                .orderNumber(generateOrderNumber())
                .deliveryAddress(request.getDeliveryAddress())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus("PENDING")
                .notes(request.getNotes())
                .build();

        // Save achat
        Achat savedAchat = achatRepository.save(achat);
        log.info("Purchase order created successfully with order number: {}", savedAchat.getOrderNumber());

        return convertToResponse(savedAchat);
    }

    /**
     * Fallback method for createAchat when services are unavailable
     */
    public AchatResponse fallbackCreateAchat(AchatRequest request, Throwable t) {
        log.error("Fallback: Unable to create purchase order - Error: {}", t.getMessage());

        // Calculate total price
        BigDecimal totalPrice = request.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        // Create a pending order that will be processed later
        Achat pendingAchat = Achat.builder()
                .userId(request.getUserId())
                .medicineId(request.getMedicineId())
                .medicineName("Unknown (Service Unavailable)")
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .totalPrice(totalPrice)
                .purchaseDate(LocalDate.now())
                .purchaseStatus(AchatStatus.PENDING)
                .orderNumber(generateOrderNumber() + "-PENDING")
                .deliveryAddress(request.getDeliveryAddress())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus("PENDING")
                .notes(request.getNotes() + " [Created in fallback mode due to service unavailability]")
                .build();

        Achat savedAchat = achatRepository.save(pendingAchat);
        log.info("Purchase order created in pending status with order number: {}", savedAchat.getOrderNumber());

        return convertToResponse(savedAchat);
    }

    /**
     * READ - Get purchase by ID
     */
    public AchatResponse getAchatById(String id) {
        log.info("Fetching purchase with ID: {}", id);

        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with ID: " + id));

        return convertToResponse(achat);
    }

    /**
     * READ - Get purchase by order number
     */
    public AchatResponse getAchatByOrderNumber(String orderNumber) {
        log.info("Fetching purchase with order number: {}", orderNumber);

        Achat achat = achatRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with order number: " + orderNumber));

        return convertToResponse(achat);
    }

    /**
     * READ - Get purchases by user
     */
    public List<AchatResponse> getPurchasesByUserId(String userId) {
        log.info("Fetching purchases for user: {}", userId);

        return achatRepository.findByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get purchases by medicine
     */
    public List<AchatResponse> getPurchasesByMedicineId(String medicineId) {
        log.info("Fetching purchases for medicine: {}", medicineId);

        return achatRepository.findByMedicineId(medicineId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get purchases by status
     */
    public List<AchatResponse> getPurchasesByStatus(AchatStatus status) {
        log.info("Fetching purchases with status: {}", status);

        return achatRepository.findByPurchaseStatus(status).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get purchases by user and status
     */
    public List<AchatResponse> getPurchasesByUserAndStatus(String userId, AchatStatus status) {
        log.info("Fetching purchases for user: {} with status: {}", userId, status);

        return achatRepository.findByUserIdAndPurchaseStatus(userId, status).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get recent purchases for a user
     */
    public List<AchatResponse> getRecentPurchasesByUserId(String userId) {
        log.info("Fetching recent purchases for user: {}", userId);

        return achatRepository.findRecentOrdersByUserId(userId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * READ - Get purchases by date range
     */
    public List<AchatResponse> getPurchasesByDateRange(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching purchases from {} to {}", startDate, endDate);

        return achatRepository.findByPurchaseDateBetween(startDate, endDate).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // ==================== UPDATE OPERATIONS ====================

    /**
     * UPDATE - Update purchase status
     */
    /**
     * UPDATE - Update purchase status (Version corrigée)
     */
    public AchatResponse updatePurchaseStatus(String id, AchatStatus newStatus) {
        log.info("Updating purchase status for ID: {} to {}", id, newStatus);

        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with ID: " + id));

        AchatStatus oldStatus = achat.getPurchaseStatus();
        achat.setPurchaseStatus(newStatus);
        achat.setUpdatedAt(LocalDateTime.now());

        // If order is delivered, update payment status
        if (newStatus == AchatStatus.DELIVERED) {
            achat.setPaymentStatus("COMPLETED");
        }

        // CORRECTION: If order is cancelled, restore medicine stock via increase-stock endpoint
        if (newStatus == AchatStatus.CANCELLED && oldStatus != AchatStatus.DELIVERED) {
            try {
                // Use the correct method to increase stock
                medicineServiceClient.increaseStock(achat.getMedicineId(), achat.getQuantity());
                log.info("Restored stock for medicine: {}", achat.getMedicineId());
            } catch (Exception e) {
                log.warn("Could not restore medicine stock: {}", e.getMessage());
            }
        }

        Achat updatedAchat = achatRepository.save(achat);
        log.info("Purchase status updated successfully: {}", id);

        return convertToResponse(updatedAchat);
    }

    /**
     * UPDATE - Update delivery address
     */
    public AchatResponse updateDeliveryAddress(String id, String newAddress) {
        log.info("Updating delivery address for purchase: {}", id);

        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with ID: " + id));

        achat.setDeliveryAddress(newAddress);
        achat.setUpdatedAt(LocalDateTime.now());

        Achat updatedAchat = achatRepository.save(achat);
        return convertToResponse(updatedAchat);
    }

    /**
     * UPDATE - Update tracking number
     */
    public AchatResponse updateTrackingNumber(String id, String trackingNumber) {
        log.info("Updating tracking number for purchase: {} to {}", id, trackingNumber);

        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with ID: " + id));

        achat.setTrackingNumber(trackingNumber);
        achat.setUpdatedAt(LocalDateTime.now());

        // If tracking number is added and status is PENDING, update to PROCESSING
        if (achat.getPurchaseStatus() == AchatStatus.PENDING) {
            achat.setPurchaseStatus(AchatStatus.PROCESSING);
        }

        Achat updatedAchat = achatRepository.save(achat);
        return convertToResponse(updatedAchat);
    }

    /**
     * UPDATE - Update payment status
     */
    public AchatResponse updatePaymentStatus(String id, String paymentStatus) {
        log.info("Updating payment status for purchase: {} to {}", id, paymentStatus);

        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with ID: " + id));

        achat.setPaymentStatus(paymentStatus);
        achat.setUpdatedAt(LocalDateTime.now());

        // If payment is completed and status is PENDING, update to CONFIRMED
        if ("COMPLETED".equals(paymentStatus) && achat.getPurchaseStatus() == AchatStatus.PENDING) {
            achat.setPurchaseStatus(AchatStatus.CONFIRMED);
        }

        Achat updatedAchat = achatRepository.save(achat);
        return convertToResponse(updatedAchat);
    }

    // ==================== DELETE OPERATIONS ====================

    /**
     * DELETE - Cancel purchase
     */
    /**
     * DELETE - Cancel purchase (Version corrigée)
     */
    public AchatResponse cancelPurchase(String id) {
        log.info("Cancelling purchase: {}", id);

        Achat achat = achatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase not found with ID: " + id));

        if (achat.getPurchaseStatus() == AchatStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel a delivered order");
        }

        if (achat.getPurchaseStatus() == AchatStatus.CANCELLED) {
            throw new RuntimeException("Order is already cancelled");
        }

        achat.setPurchaseStatus(AchatStatus.CANCELLED);
        achat.setUpdatedAt(LocalDateTime.now());

        // CORRECTION: Restore medicine stock via increase-stock endpoint
        try {
            medicineServiceClient.increaseStock(achat.getMedicineId(), achat.getQuantity());
            log.info("Restored stock for medicine: {}", achat.getMedicineId());
        } catch (Exception e) {
            log.warn("Could not restore medicine stock: {}", e.getMessage());
        }

        Achat cancelledAchat = achatRepository.save(achat);
        log.info("Purchase cancelled successfully: {}", id);

        return convertToResponse(cancelledAchat);
    }

    // ==================== STATISTICS ====================

    /**
     * Count purchases by status
     */
    public long countPurchasesByStatus(AchatStatus status) {
        return achatRepository.countByPurchaseStatus(status);
    }

    /**
     * Count purchases by user and status
     */
    public long countPurchasesByUserAndStatus(String userId, AchatStatus status) {
        return achatRepository.countByUserIdAndPurchaseStatus(userId, status);
    }

    /**
     * Calculate total sales for a period
     */
    public BigDecimal calculateTotalSales(LocalDate startDate, LocalDate endDate) {
        log.info("Calculating total sales from {} to {}", startDate, endDate);
        return achatRepository.calculateTotalSales(startDate, endDate);
    }

    /**
     * Calculate total sales by user
     */
    public BigDecimal calculateTotalSalesByUser(String userId) {
        log.info("Calculating total sales for user: {}", userId);
        return achatRepository.calculateTotalSalesByUser(userId);
    }

    /**
     * Get best selling medicines
     */
    public List<Object[]> getBestSellingMedicines() {
        log.info("Fetching best selling medicines");
        return achatRepository.findBestSellingMedicines();
    }

    /**
     * Get top spending users
     */
    public List<Object[]> getTopSpendingUsers() {
        log.info("Fetching top spending users");
        return achatRepository.findTopSpendingUsers();
    }

    /**
     * Get daily sales for a period
     */
    public List<Object[]> getDailySales(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching daily sales from {} to {}", startDate, endDate);
        return achatRepository.getDailySales(startDate, endDate);
    }

    /**
     * Get total revenue
     */
    public BigDecimal getTotalRevenue() {
        return achatRepository.calculateTotalSales(LocalDate.MIN, LocalDate.MAX);
    }

    /**
     * Check if user has purchased a specific medicine
     */
    public boolean hasUserPurchasedMedicine(String userId, String medicineId) {
        return achatRepository.existsByUserIdAndMedicineIdAndPurchaseStatus(
                userId, medicineId, AchatStatus.DELIVERED);
    }

    /**
     * Get sales statistics summary
     */
    public SalesStatisticsDTO getSalesStatistics(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching sales statistics from {} to {}", startDate, endDate);

        BigDecimal totalSales = achatRepository.calculateTotalSales(startDate, endDate);
        Long totalOrders = achatRepository.countByPurchaseStatus(AchatStatus.DELIVERED);
        List<Object[]> bestSelling = achatRepository.findBestSellingMedicines();

        return SalesStatisticsDTO.builder()
                .totalSales(totalSales != null ? totalSales : BigDecimal.ZERO)
                .totalOrders(totalOrders != null ? totalOrders : 0L)
                .startDate(startDate)
                .endDate(endDate)
                .bestSellingMedicines(bestSelling)
                .build();
    }
}