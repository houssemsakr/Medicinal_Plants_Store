package com.example.achatservice.client;

import com.example.achatservice.dto.ApiResponse;
import com.example.achatservice.dto.MedicineResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "medicine-service", url = "${medicine.service.url:http://localhost:8082}")
public interface MedicineServiceClient {

    @GetMapping("/api/v1/medicines/{id}")
    ApiResponse<MedicineResponse> getMedicineById(@PathVariable("id") String id);
// Ajouter cette méthode dans MedicineServiceClient.java

    @PostMapping("/api/v1/medicines/{id}/increase-stock")
    ApiResponse<Void> increaseStock(
            @PathVariable("id") String id,
            @RequestParam("quantity") Integer quantity);

      @PatchMapping("/api/v1/medicines/{id}/availability")
    ApiResponse<MedicineResponse> updateMedicineAvailability(
            @PathVariable("id") String id,
            @RequestParam("available") Boolean available);

    // Correction 2: Ajout d'une méthode dédiée pour la réduction de stock
    // Note: Cet endpoint n'existe pas encore dans MedicineService, nous allons l'ajouter
    @PostMapping("/api/v1/medicines/{id}/reduce-stock")
    ApiResponse<Void> reduceStock(
            @PathVariable("id") String id,
            @RequestParam("quantity") Integer quantity);

    @GetMapping("/api/v1/medicines/{id}/available")
    ApiResponse<Boolean> checkMedicineAvailability(@PathVariable("id") String id);
}