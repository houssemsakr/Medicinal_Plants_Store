// com.example.medicineservice.controllers.AIController.java
package com.example.medicineservice.controllers;

import com.example.medicineservice.client.AIServiceClient;
import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.ChatRequestDTO;
import com.example.medicineservice.dto.ChatResponseDTO;
import com.example.medicineservice.dto.DiseaseAnalysisDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AIController {

    private final AIServiceClient aiServiceClient;

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Object>> checkHealth() {
        log.info("GET /api/v1/ai/health - Checking AI service health");
        return ResponseEntity.ok(aiServiceClient.checkHealth());
    }

    @PostMapping(value = "/analyze-plant", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DiseaseAnalysisDTO>> analyzePlant(
            @RequestParam("file") MultipartFile file) {
        log.info("POST /api/v1/ai/analyze-plant - Analyzing plant image");
        return ResponseEntity.ok(aiServiceClient.analyzePlant(file));
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatResponseDTO>> chat(@RequestBody ChatRequestDTO request) {
        log.info("POST /api/v1/ai/chat - Sending chat message: {}", request.getMessage());
        return ResponseEntity.ok(aiServiceClient.chat(request));
    }
}