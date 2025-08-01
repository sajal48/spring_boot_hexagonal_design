package com.sajal.invertory_service.domain.port.in;

import com.sajal.invertory_service.domain.model.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Primary port (driving port) for inventory business operations.
 * This interface defines the use cases that the application core exposes
 * following the Interface Segregation Principle.
 */
public interface InventoryServicePort {

    /**
     * Creates a new inventory item.
     * 
     * @param inventory the inventory item to create
     * @return the created inventory item
     * @throws IllegalArgumentException if inventory data is invalid
     * @throws IllegalStateException if SKU already exists
     */
    Inventory createInventory(Inventory inventory);

    /**
     * Retrieves an inventory item by its ID.
     * 
     * @param id the inventory ID
     * @return the inventory item
     * @throws EntityNotFoundException if inventory not found
     */
    Inventory getInventoryById(Long id);

    /**
     * Retrieves an inventory item by its SKU.
     * 
     * @param sku the stock keeping unit
     * @return the inventory item
     * @throws EntityNotFoundException if inventory not found
     */
    Inventory getInventoryBySku(String sku);

    /**
     * Retrieves all inventory items.
     * 
     * @return list of all inventory items
     */
    List<Inventory> getAllInventory();

    /**
     * Retrieves all inventory items with pagination.
     * 
     * @param pageable pagination information
     * @return page of inventory items
     */
    Page<Inventory> getAllInventory(Pageable pageable);

    /**
     * Updates an existing inventory item.
     * 
     * @param id the inventory ID
     * @param updatedInventory the updated inventory data
     * @param version the current version for optimistic locking
     * @return the updated inventory item
     * @throws EntityNotFoundException if inventory not found
     * @throws OptimisticLockingFailureException if version mismatch
     */
    Inventory updateInventory(Long id, Inventory updatedInventory, Long version);

    /**
     * Reduces inventory quantity.
     * 
     * @param id the inventory ID
     * @param amount the amount to reduce
     * @return the updated inventory item
     * @throws EntityNotFoundException if inventory not found
     * @throws IllegalArgumentException if insufficient quantity
     */
    Inventory reduceInventoryQuantity(Long id, int amount);

    /**
     * Increases inventory quantity.
     * 
     * @param id the inventory ID
     * @param amount the amount to increase
     * @return the updated inventory item
     * @throws EntityNotFoundException if inventory not found
     */
    Inventory increaseInventoryQuantity(Long id, int amount);

    /**
     * Deletes an inventory item by ID.
     * 
     * @param id the inventory ID
     * @throws EntityNotFoundException if inventory not found
     */
    void deleteInventory(Long id);

    /**
     * Checks if an inventory item exists by ID.
     * 
     * @param id the inventory ID
     * @return true if exists, false otherwise
     */
    boolean existsById(Long id);

    /**
     * Gets the total count of inventory items.
     * 
     * @return the total count
     */
    long getTotalCount();
}
