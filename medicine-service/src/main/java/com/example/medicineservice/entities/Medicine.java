package com.example.medicineservice.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "medicines")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "name", unique = true, nullable = false, length = 100)
    @NotBlank(message = "Medicine name is required")
    @Size(min = 2, max = 100, message = "Medicine name must be between 2 and 100 characters")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "medicine_type", nullable = false)
    @NotNull(message = "Medicine type is required")
    private MedicineType medicineType;

    @Column(columnDefinition = "TEXT")
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Reference is required")
    @Size(max = 50, message = "Reference cannot exceed 50 characters")
    private String reference;

    @Builder.Default
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Builder.Default
    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

    @Column(nullable = false)
    @NotBlank(message = "Manufacturer is required")
    @Size(max = 100, message = "Manufacturer cannot exceed 100 characters")
    private String manufacturer;

    @Column(name = "photo_url")
    private String photoUrl;

    /**
     * Réduire le stock après un achat
     */
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (this.stockQuantity < quantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + this.stockQuantity + ", Requested: " + quantity);
        }
        this.stockQuantity -= quantity;
        this.isAvailable = this.stockQuantity > 0;
    }

    /**
     * Augmenter le stock (réapprovisionnement ou annulation)
     */
    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.stockQuantity += quantity;
        this.isAvailable = true;
    }

    /**
     * Vérifier si la quantité demandée est disponible
     */
    public boolean hasEnoughStock(int requestedQuantity) {
        return this.stockQuantity >= requestedQuantity;
    }
}