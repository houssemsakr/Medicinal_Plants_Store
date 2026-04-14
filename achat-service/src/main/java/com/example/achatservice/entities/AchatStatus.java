package com.example.achatservice.entities;

public enum AchatStatus {
    PENDING,      // En attente de confirmation
    CONFIRMED,    // Confirmé
    PROCESSING,   // En traitement
    SHIPPED,      // Expédié
    DELIVERED,    // Livré
    CANCELLED,    // Annulé
    REFUNDED      // Remboursé
}