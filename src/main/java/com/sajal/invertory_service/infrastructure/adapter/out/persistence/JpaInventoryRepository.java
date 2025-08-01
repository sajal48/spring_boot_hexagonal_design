package com.sajal.invertory_service.infrastructure.adapter.out.persistence;

import com.sajal.invertory_service.domain.model.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository interface for Inventory entity.
 * This extends JpaRepository to provide basic CRUD operations.
 */
@Repository
public interface JpaInventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * Finds an inventory item by its SKU.
     *
     * @param sku the stock keeping unit
     * @return optional containing the inventory if found
     */
    Optional<Inventory> findBySku(String sku);

    /**
     * Checks if an inventory item exists by SKU.
     *
     * @param sku the stock keeping unit
     * @return true if exists, false otherwise
     */
    boolean existsBySku(String sku);

    /**
     * Custom query to find all inventory items with enhanced performance.
     *
     * @param pageable pagination information
     * @return page of inventory items
     */
    @Query("SELECT i FROM Inventory i ORDER BY i.createdDate DESC")
    Page<Inventory> findAllOrderByCreatedDateDesc(Pageable pageable);
}
