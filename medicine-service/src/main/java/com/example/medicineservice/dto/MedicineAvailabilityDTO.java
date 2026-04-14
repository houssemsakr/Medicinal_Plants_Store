package com.example.medicineservice.dto;

import com.example.medicineservice.responses.MedicineResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicineAvailabilityDTO {

    // Medicine details
    private MedicineResponse medicine;

    // Purchase history (renamed from currentPrescriptions)
    private List<AchatDTO> purchases;

    // Statistics
    private int totalPurchasesCount;
    private int totalQuantitySold;
    private BigDecimal totalRevenue;

    // Additional info
    private String message;
}