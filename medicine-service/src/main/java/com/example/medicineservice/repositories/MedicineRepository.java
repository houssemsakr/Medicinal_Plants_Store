package com.example.medicineservice.repositories;

import com.example.medicineservice.entities.Medicine;
import com.example.medicineservice.entities.MedicineType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, String> {

    Optional<Medicine> findByName(String name);

    Optional<Medicine> findByReference(String reference);

    List<Medicine> findByMedicineType(MedicineType medicineType);

    List<Medicine> findByManufacturer(String manufacturer);

    List<Medicine> findByIsAvailable(boolean isAvailable);

    List<Medicine> findByStockQuantityGreaterThan(int quantity);

    boolean existsByName(String name);

    boolean existsByReference(String reference);

    boolean existsByNameAndIdNot(String name, String id);

    boolean existsByReferenceAndIdNot(String reference, String id);

    @Query("SELECT m FROM Medicine m WHERE " +
            "(:medicineType IS NULL OR m.medicineType = :medicineType) AND " +
            "(:minPrice IS NULL OR m.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR m.price <= :maxPrice) AND " +
            "(:manufacturer IS NULL OR m.manufacturer = :manufacturer) AND " +
            "(:isAvailable IS NULL OR m.isAvailable = :isAvailable)")
    List<Medicine> searchMedicines(
            @Param("medicineType") MedicineType medicineType,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("manufacturer") String manufacturer,
            @Param("isAvailable") Boolean isAvailable);

    @Query("SELECT COUNT(m) FROM Medicine m WHERE m.isAvailable = true AND m.stockQuantity > 0")
    long countAvailableMedicines();

    long countByMedicineType(MedicineType medicineType);

    @Query("SELECT m FROM Medicine m WHERE m.stockQuantity < :threshold")
    List<Medicine> findLowStockMedicines(@Param("threshold") int threshold);
}