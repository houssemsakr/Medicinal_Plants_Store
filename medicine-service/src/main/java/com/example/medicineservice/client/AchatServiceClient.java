package com.example.medicineservice.client;

import com.example.medicineservice.dto.AchatDTO;
import com.example.medicineservice.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "achat-service", url = "${achat.service.url:http://localhost:8083}", fallback = AchatServiceFallback.class)
public interface AchatServiceClient {

    /**
     * Récupérer tous les achats pour un médicament donné
     */
    @GetMapping("/api/v1/achats/medicine/{medicineId}")
    ApiResponse<List<AchatDTO>> getPurchasesByMedicineId(@PathVariable("medicineId") String medicineId);

    /**
     * Vérifier si un médicament a été acheté par un utilisateur
     */
    @GetMapping("/api/v1/achats/check/user/{userId}/medicine/{medicineId}")
    ApiResponse<Boolean> hasUserPurchasedMedicine(@PathVariable("userId") String userId,
                                                  @PathVariable("medicineId") String medicineId);

    /**
     * Obtenir les statistiques de vente d'un médicament
     */
    @GetMapping("/api/v1/achats/statistics/medicine/{medicineId}")
    ApiResponse<Object> getMedicineSalesStatistics(@PathVariable("medicineId") String medicineId);
}