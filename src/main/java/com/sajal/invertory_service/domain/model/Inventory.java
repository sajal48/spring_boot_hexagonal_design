package com.sajal.invertory_service.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain entity for Inventory following DDD principles.
 * This entity is part of the core domain and contains business logic.
 */
@Entity
@Table(name = "inventory")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String productName;

    @Column(nullable = false, unique = true, length = 100)
    private String sku;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime lastUpdatedDate;

    @Version
    private Long version;

    // Business logic methods following Domain-Driven Design

    /**
     * Reduces the inventory quantity by the specified amount.
     *
     * @param amount the amount to reduce
     * @throws IllegalArgumentException if amount is negative or exceeds available quantity
     */
    public void reduceQuantity(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount to reduce cannot be negative");
        }
        if (this.quantity < amount) {
            throw new IllegalArgumentException("Insufficient inventory quantity");
        }
        this.quantity -= amount;
    }

    /**
     * Increases the inventory quantity by the specified amount.
     *
     * @param amount the amount to add
     * @throws IllegalArgumentException if amount is negative
     */
    public void increaseQuantity(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount to add cannot be negative");
        }
        this.quantity += amount;
    }

    /**
     * Updates the price of the inventory item.
     *
     * @param newPrice the new price
     * @throws IllegalArgumentException if price is null or negative
     */
    public void updatePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be null or negative");
        }
        this.price = newPrice;
    }

    /**
     * Checks if the inventory item is in stock.
     *
     * @return true if quantity is greater than 0
     */
    public boolean isInStock() {
        return this.quantity > 0;
    }

    /**
     * Checks if the inventory is low stock based on a threshold.
     *
     * @param threshold the minimum quantity threshold
     * @return true if quantity is at or below threshold
     */
    public boolean isLowStock(int threshold) {
        return this.quantity <= threshold;
    }
}
