package com.example.achatservice.dto;

import com.example.achatservice.enums.AchatStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AchatResponse {
    private String id;
    private String userId;
    private String medicineId;
    private String medicineName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private LocalDate purchaseDate;
    private AchatStatus purchaseStatus;
    private String orderNumber;
    private String deliveryAddress;
    private String paymentMethod;
    private String paymentStatus;
    private String trackingNumber;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}