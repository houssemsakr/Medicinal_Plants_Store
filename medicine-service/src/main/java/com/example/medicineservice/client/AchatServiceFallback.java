package com.example.medicineservice.client;

import com.example.medicineservice.dto.AchatDTO;
import com.example.medicineservice.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class AchatServiceFallback implements AchatServiceClient {

    @Override
    public ApiResponse<List<AchatDTO>> getPurchasesByMedicineId(String medicineId) {
        log.error("Fallback: Achat service is unavailable for medicineId: {}", medicineId);
        return ApiResponse.<List<AchatDTO>>builder()
                .success(false)
                .message("Achat service is currently unavailable")
                .data(new ArrayList<>())
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiResponse<Boolean> hasUserPurchasedMedicine(String userId, String medicineId) {
        log.error("Fallback: Achat service is unavailable for checking user: {} medicine: {}", userId, medicineId);
        return ApiResponse.<Boolean>builder()
                .success(false)
                .message("Achat service is currently unavailable")
                .data(false)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiResponse<Object> getMedicineSalesStatistics(String medicineId) {
        log.error("Fallback: Achat service is unavailable for sales statistics of medicine: {}", medicineId);
        return ApiResponse.<Object>builder()
                .success(false)
                .message("Achat service is currently unavailable")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}