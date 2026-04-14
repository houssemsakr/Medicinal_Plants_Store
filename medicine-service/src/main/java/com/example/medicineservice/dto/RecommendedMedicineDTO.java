// com.example.medicineservice.dto.RecommendedMedicineDTO.java
package com.example.medicineservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendedMedicineDTO {
    private String name;
    private String type;
    private String description;
}