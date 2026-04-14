// com.example.medicineservice.client.AIServiceClient.java
package com.example.medicineservice.client;

import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.DiseaseAnalysisDTO;
import com.example.medicineservice.dto.ChatRequestDTO;
import com.example.medicineservice.dto.ChatResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(name = "ai-service", url = "${ai.service.url:http://localhost:8000}", fallback = AIServiceFallback.class)
public interface AIServiceClient {

    @GetMapping("/api/health")
    ApiResponse<Object> checkHealth();

    @PostMapping(value = "/api/analyze-plant", consumes = "multipart/form-data")
    ApiResponse<DiseaseAnalysisDTO> analyzePlant(@RequestPart("file") MultipartFile file);

    @PostMapping("/api/chat")
    ApiResponse<ChatResponseDTO> chat(@RequestBody ChatRequestDTO request);
}