package com.example.achatservice.dto;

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
    private String medicineType;
    private String description;
    private BigDecimal price;
    private String reference;
    private String manufacturer;
    private Boolean isAvailable;
    private String photoUrl;
}