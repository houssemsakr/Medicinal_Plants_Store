package com.example.achatservice.controllers;

import com.example.achatservice.dto.*;
import com.example.achatservice.enums.AchatStatus;
import com.example.achatservice.services.AchatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/achats")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AchatController {

    private final AchatService achatService;

    // ==================== CREATE ====================

    @PostMapping
    public ResponseEntity<ApiResponse<AchatResponse>> createAchat(@Valid @RequestBody AchatRequest request) {
        log.info("POST /api/v1/achats - Creating new purchase order");
        AchatResponse response = achatService.createAchat(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Purchase order created successfully"));
    }

    // ==================== READ ====================

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AchatResponse>> getAchatById(@PathVariable String id) {
        log.info("GET /api/v1/achats/{} - Fetching purchase by ID", id);
        AchatResponse response = achatService.getAchatById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Purchase fetched successfully"));
    }

    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<ApiResponse<AchatResponse>> getAchatByOrderNumber(@PathVariable String orderNumber) {
        log.info("GET /api/v1/achats/order/{} - Fetching purchase by order number", orderNumber);
        AchatResponse response = achatService.getAchatByOrderNumber(orderNumber);
        return ResponseEntity.ok(ApiResponse.success(response, "Purchase fetched successfully"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AchatResponse>>> getPurchasesByUserId(@PathVariable String userId) {
        log.info("GET /api/v1/achats/user/{} - Fetching purchases by user", userId);
        List<AchatResponse> response = achatService.getPurchasesByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "User purchases fetched successfully"));
    }

    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<ApiResponse<List<AchatResponse>>> getRecentPurchasesByUserId(@PathVariable String userId) {
        log.info("GET /api/v1/achats/user/{}/recent - Fetching recent purchases", userId);
        List<AchatResponse> response = achatService.getRecentPurchasesByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Recent purchases fetched successfully"));
    }

    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<ApiResponse<List<AchatResponse>>> getPurchasesByUserAndStatus(
            @PathVariable String userId,
            @PathVariable AchatStatus status) {
        log.info("GET /api/v1/achats/user/{}/status/{} - Fetching purchases by user and status", userId, status);
        List<AchatResponse> response = achatService.getPurchasesByUserAndStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success(response, "User purchases by status fetched successfully"));
    }

    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<ApiResponse<List<AchatResponse>>> getPurchasesByMedicineId(@PathVariable String medicineId) {
        log.info("GET /api/v1/achats/medicine/{} - Fetching purchases by medicine", medicineId);
        List<AchatResponse> response = achatService.getPurchasesByMedicineId(medicineId);
        return ResponseEntity.ok(ApiResponse.success(response, "Medicine purchases fetched successfully"));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<AchatResponse>>> getPurchasesByStatus(@PathVariable AchatStatus status) {
        log.info("GET /api/v1/achats/status/{} - Fetching purchases by status", status);
        List<AchatResponse> response = achatService.getPurchasesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(response, "Purchases by status fetched successfully"));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<AchatResponse>>> getPurchasesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("GET /api/v1/achats/date-range - Fetching purchases from {} to {}", startDate, endDate);
        List<AchatResponse> response = achatService.getPurchasesByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(response, "Purchases by date range fetched successfully"));
    }

    // ==================== UPDATE ====================

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<AchatResponse>> updatePurchaseStatus(
            @PathVariable String id,
            @RequestParam AchatStatus status) {
        log.info("PATCH /api/v1/achats/{}/status - Updating purchase status to {}", id, status);
        AchatResponse response = achatService.updatePurchaseStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(response, "Purchase status updated successfully"));
    }

    @PatchMapping("/{id}/address")
    public ResponseEntity<ApiResponse<AchatResponse>> updateDeliveryAddress(
            @PathVariable String id,
            @RequestParam String address) {
        log.info("PATCH /api/v1/achats/{}/address - Updating delivery address", id);
        AchatResponse response = achatService.updateDeliveryAddress(id, address);
        return ResponseEntity.ok(ApiResponse.success(response, "Delivery address updated successfully"));
    }

    @PatchMapping("/{id}/tracking")
    public ResponseEntity<ApiResponse<AchatResponse>> updateTrackingNumber(
            @PathVariable String id,
            @RequestParam String trackingNumber) {
        log.info("PATCH /api/v1/achats/{}/tracking - Updating tracking number to {}", id, trackingNumber);
        AchatResponse response = achatService.updateTrackingNumber(id, trackingNumber);
        return ResponseEntity.ok(ApiResponse.success(response, "Tracking number updated successfully"));
    }

    @PatchMapping("/{id}/payment")
    public ResponseEntity<ApiResponse<AchatResponse>> updatePaymentStatus(
            @PathVariable String id,
            @RequestParam String paymentStatus) {
        log.info("PATCH /api/v1/achats/{}/payment - Updating payment status to {}", id, paymentStatus);
        AchatResponse response = achatService.updatePaymentStatus(id, paymentStatus);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment status updated successfully"));
    }

    // ==================== DELETE ====================

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<AchatResponse>> cancelPurchase(@PathVariable String id) {
        log.info("DELETE /api/v1/achats/{}/cancel - Cancelling purchase", id);
        AchatResponse response = achatService.cancelPurchase(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Purchase cancelled successfully"));
    }

    // ==================== STATISTICS ====================

    @GetMapping("/count/status/{status}")
    public ResponseEntity<ApiResponse<Long>> countPurchasesByStatus(@PathVariable AchatStatus status) {
        log.info("GET /api/v1/achats/count/status/{} - Counting purchases by status", status);
        long count = achatService.countPurchasesByStatus(status);
        return ResponseEntity.ok(ApiResponse.success(count, "Purchase count fetched successfully"));
    }

    @GetMapping("/count/user/{userId}/status/{status}")
    public ResponseEntity<ApiResponse<Long>> countPurchasesByUserAndStatus(
            @PathVariable String userId,
            @PathVariable AchatStatus status) {
        log.info("GET /api/v1/achats/count/user/{}/status/{} - Counting purchases by user and status", userId, status);
        long count = achatService.countPurchasesByUserAndStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success(count, "Purchase count fetched successfully"));
    }

    @GetMapping("/statistics/sales")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateTotalSales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("GET /api/v1/achats/statistics/sales - Calculating total sales from {} to {}", startDate, endDate);
        BigDecimal total = achatService.calculateTotalSales(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(total, "Total sales calculated successfully"));
    }

    @GetMapping("/statistics/user/{userId}/total-spent")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateTotalSalesByUser(@PathVariable String userId) {
        log.info("GET /api/v1/achats/statistics/user/{}/total-spent - Calculating total spent by user", userId);
        BigDecimal total = achatService.calculateTotalSalesByUser(userId);
        return ResponseEntity.ok(ApiResponse.success(total, "Total spent calculated successfully"));
    }

    @GetMapping("/statistics/best-selling")
    public ResponseEntity<ApiResponse<List<Object[]>>> getBestSellingMedicines() {
        log.info("GET /api/v1/achats/statistics/best-selling - Fetching best selling medicines");
        List<Object[]> bestSelling = achatService.getBestSellingMedicines();
        return ResponseEntity.ok(ApiResponse.success(bestSelling, "Best selling medicines fetched successfully"));
    }

    @GetMapping("/statistics/top-spending-users")
    public ResponseEntity<ApiResponse<List<Object[]>>> getTopSpendingUsers() {
        log.info("GET /api/v1/achats/statistics/top-spending-users - Fetching top spending users");
        List<Object[]> topUsers = achatService.getTopSpendingUsers();
        return ResponseEntity.ok(ApiResponse.success(topUsers, "Top spending users fetched successfully"));
    }

    @GetMapping("/statistics/daily-sales")
    public ResponseEntity<ApiResponse<List<Object[]>>> getDailySales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("GET /api/v1/achats/statistics/daily-sales - Fetching daily sales from {} to {}", startDate, endDate);
        List<Object[]> dailySales = achatService.getDailySales(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(dailySales, "Daily sales fetched successfully"));
    }

    @GetMapping("/statistics/revenue")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalRevenue() {
        log.info("GET /api/v1/achats/statistics/revenue - Fetching total revenue");
        BigDecimal revenue = achatService.getTotalRevenue();
        return ResponseEntity.ok(ApiResponse.success(revenue, "Total revenue fetched successfully"));
    }

    @GetMapping("/statistics/summary")
    public ResponseEntity<ApiResponse<SalesStatisticsDTO>> getSalesStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("GET /api/v1/achats/statistics/summary - Fetching sales statistics from {} to {}", startDate, endDate);
        SalesStatisticsDTO statistics = achatService.getSalesStatistics(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(statistics, "Sales statistics fetched successfully"));
    }

    @GetMapping("/check/user/{userId}/medicine/{medicineId}")
    public ResponseEntity<ApiResponse<Boolean>> hasUserPurchasedMedicine(
            @PathVariable String userId,
            @PathVariable String medicineId) {
        log.info("GET /api/v1/achats/check/user/{}/medicine/{} - Checking if user purchased medicine", userId, medicineId);
        boolean hasPurchased = achatService.hasUserPurchasedMedicine(userId, medicineId);
        return ResponseEntity.ok(ApiResponse.success(hasPurchased, "Purchase check completed"));
    }
}