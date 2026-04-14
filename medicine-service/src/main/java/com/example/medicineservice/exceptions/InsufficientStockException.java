package com.example.medicineservice.exceptions;

/**
 * Exception thrown when there is insufficient stock for a medicine.
 * This exception is typically thrown when a customer tries to purchase
 * more units than available in stock.
 */
public class InsufficientStockException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new InsufficientStockException with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public InsufficientStockException(String message) {
        super(message);
    }

    /**
     * Constructs a new InsufficientStockException with the specified detail message and cause.
     *
     * @param message the detail message explaining the cause of the exception
     * @param cause the cause of the exception
     */
    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Factory method to create an exception with medicine details.
     *
     * @param medicineName the name of the medicine
     * @param requestedQuantity the quantity requested
     * @param availableQuantity the quantity available in stock
     * @return a new InsufficientStockException with formatted message
     */
    public static InsufficientStockException forMedicine(String medicineName,
                                                         int requestedQuantity,
                                                         int availableQuantity) {
        String message = String.format(
                "Insufficient stock for medicine '%s'. Requested: %d, Available: %d",
                medicineName,
                requestedQuantity,
                availableQuantity
        );
        return new InsufficientStockException(message);
    }

    /**
     * Factory method to create an exception for a specific medicine by ID.
     *
     * @param medicineId the ID of the medicine
     * @param requestedQuantity the quantity requested
     * @return a new InsufficientStockException with formatted message
     */
    public static InsufficientStockException forMedicineId(String medicineId,
                                                           int requestedQuantity) {
        String message = String.format(
                "Insufficient stock for medicine with ID: %s. Requested: %d",
                medicineId,
                requestedQuantity
        );
        return new InsufficientStockException(message);
    }

    /**
     * Factory method to create an exception when a medicine is out of stock.
     *
     * @param medicineName the name of the medicine
     * @return a new InsufficientStockException with formatted message
     */
    public static InsufficientStockException outOfStock(String medicineName) {
        String message = String.format(
                "Medicine '%s' is currently out of stock",
                medicineName
        );
        return new InsufficientStockException(message);
    }
}