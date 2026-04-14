// com.example.medicineservice.client.AIServiceFallback.java
package com.example.medicineservice.client;

import com.example.medicineservice.dto.ApiResponse;
import com.example.medicineservice.dto.DiseaseAnalysisDTO;
import com.example.medicineservice.dto.ChatRequestDTO;
import com.example.medicineservice.dto.ChatResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class AIServiceFallback implements AIServiceClient {

    @Override
    public ApiResponse<Object> checkHealth() {
        log.error("Fallback: AI service is unavailable");
        return ApiResponse.<Object>builder()
                .success(false)
                .message("AI service is currently unavailable")
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiResponse<DiseaseAnalysisDTO> analyzePlant(MultipartFile file) {
        log.error("Fallback: AI service is unavailable for plant analysis");

        DiseaseAnalysisDTO fallback = DiseaseAnalysisDTO.builder()
                .success(false)
                .diseaseName("Service indisponible")
                .confidence(0.0)
                .description("Le service d'analyse IA est temporairement indisponible. Veuillez réessayer plus tard.")
                .recommendedMedicines(List.of())
                .message("Service IA indisponible")
                .build();

        return ApiResponse.<DiseaseAnalysisDTO>builder()
                .success(false)
                .message("AI service is currently unavailable")
                .data(fallback)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiResponse<ChatResponseDTO> chat(ChatRequestDTO request) {
        log.error("Fallback: AI service is unavailable for chat");

        ChatResponseDTO fallback = ChatResponseDTO.builder()
                .response("Désolé, le service d'assistant IA est temporairement indisponible. Veuillez réessayer plus tard.")
                .build();

        return ApiResponse.<ChatResponseDTO>builder()
                .success(false)
                .message("AI service is currently unavailable")
                .data(fallback)
                .timestamp(LocalDateTime.now())
                .build();
    }
}