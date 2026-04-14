package com.example.achatservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesStatisticsDTO {
    private BigDecimal totalSales;
    private Long totalOrders;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Object[]> bestSellingMedicines;
}