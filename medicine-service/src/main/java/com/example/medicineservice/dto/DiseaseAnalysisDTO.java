// com.example.medicineservice.dto.DiseaseAnalysisDTO.java
package com.example.medicineservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiseaseAnalysisDTO {
    private boolean success;
    private String diseaseKey;
    private String diseaseName;
    private Double confidence;
    private String description;
    private String causes;
    private List<RecommendedMedicineDTO> recommendedMedicines;
    private String prevention;
    private String message;
}