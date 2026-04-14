package com.example.medicineservice.responses;

import com.example.medicineservice.entities.MedicineType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicineResponse {
    private String id;
    private String name;
    private MedicineType medicineType;
    private String description;
    private BigDecimal price;
    private String reference;
    private String manufacturer;
    private Boolean isAvailable;
    private Integer stockQuantity;
    private String photoUrl;
}