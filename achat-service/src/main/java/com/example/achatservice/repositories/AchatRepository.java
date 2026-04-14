package com.example.achatservice.repositories;

import com.example.achatservice.entities.Achat;
import com.example.achatservice.enums.AchatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AchatRepository extends JpaRepository<Achat, String> {

    // Find by user
    List<Achat> findByUserId(String userId);

    // Find by medicine
    List<Achat> findByMedicineId(String medicineId);

    // Find by status
    List<Achat> findByPurchaseStatus(AchatStatus status);

    // Find by user and status
    List<Achat> findByUserIdAndPurchaseStatus(String userId, AchatStatus status);

    // Find by order number
    Optional<Achat> findByOrderNumber(String orderNumber);

    // Find by date range
    List<Achat> findByPurchaseDateBetween(LocalDate startDate, LocalDate endDate);

    // Find recent orders by user
    @Query("SELECT a FROM Achat a WHERE a.userId = :userId ORDER BY a.createdAt DESC")
    List<Achat> findRecentOrdersByUserId(@Param("userId") String userId);

    // Find by status and date
    List<Achat> findByPurchaseStatusAndPurchaseDateBetween(AchatStatus status, LocalDate startDate, LocalDate endDate);

    // Count by status
    long countByPurchaseStatus(AchatStatus status);

    // Count by user and status
    long countByUserIdAndPurchaseStatus(String userId, AchatStatus status);

    // Calculate total sales
    @Query("SELECT COALESCE(SUM(a.totalPrice), 0) FROM Achat a WHERE a.purchaseStatus = 'DELIVERED' AND a.purchaseDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalSales(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Calculate total sales by user
    @Query("SELECT COALESCE(SUM(a.totalPrice), 0) FROM Achat a WHERE a.userId = :userId AND a.purchaseStatus = 'DELIVERED'")
    BigDecimal calculateTotalSalesByUser(@Param("userId") String userId);

    // Find best selling medicines
    @Query("SELECT a.medicineId, a.medicineName, SUM(a.quantity) as totalQuantity, SUM(a.totalPrice) as totalRevenue " +
            "FROM Achat a WHERE a.purchaseStatus = 'DELIVERED' " +
            "GROUP BY a.medicineId, a.medicineName " +
            "ORDER BY totalQuantity DESC")
    List<Object[]> findBestSellingMedicines();

    // Find top spending users
    @Query("SELECT a.userId, SUM(a.totalPrice) as totalSpent " +
            "FROM Achat a WHERE a.purchaseStatus = 'DELIVERED' " +
            "GROUP BY a.userId " +
            "ORDER BY totalSpent DESC")
    List<Object[]> findTopSpendingUsers();

    // Get daily sales for a period
    @Query("SELECT a.purchaseDate, SUM(a.totalPrice) FROM Achat a " +
            "WHERE a.purchaseStatus = 'DELIVERED' AND a.purchaseDate BETWEEN :startDate AND :endDate " +
            "GROUP BY a.purchaseDate ORDER BY a.purchaseDate")
    List<Object[]> getDailySales(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Check if user has purchased a specific medicine
    boolean existsByUserIdAndMedicineIdAndPurchaseStatus(String userId, String medicineId, AchatStatus status);

    // Count purchases by payment method
    @Query("SELECT a.paymentMethod, COUNT(a) FROM Achat a GROUP BY a.paymentMethod")
    List<Object[]> countByPaymentMethod();
}