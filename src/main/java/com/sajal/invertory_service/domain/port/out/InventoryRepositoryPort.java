package com.sajal.invertory_service.domain.port.out;

import com.sajal.invertory_service.domain.model.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Secondary port (driven port) for inventory data access.
 * This interface defines the contract for data persistence operations
 * following the Dependency Inversion Principle.
 */
public interface InventoryRepositoryPort {

    /**
     * Saves an inventory item.
     * 
     * @param inventory the inventory item to save
     * @return the saved inventory item
     */
    Inventory save(Inventory inventory);

    /**
     * Finds an inventory item by its ID.
     * 
     * @param id the inventory ID
     * @return optional containing the inventory if found
     */
    Optional<Inventory> findById(Long id);

    /**
     * Finds an inventory item by its SKU.
     * 
     * @param sku the stock keeping unit
     * @return optional containing the inventory if found
     */
    Optional<Inventory> findBySku(String sku);

    /**
     * Finds all inventory items.
     * 
     * @return list of all inventory items
     */
    List<Inventory> findAll();

    /**
     * Finds all inventory items with pagination.
     * 
     * @param pageable pagination information
     * @return page of inventory items
     */
    Page<Inventory> findAll(Pageable pageable);

    /**
     * Checks if an inventory item exists by ID.
     * 
     * @param id the inventory ID
     * @return true if exists, false otherwise
     */
    boolean existsById(Long id);

    /**
     * Checks if an inventory item exists by SKU.
     * 
     * @param sku the stock keeping unit
     * @return true if exists, false otherwise
     */
    boolean existsBySku(String sku);

    /**
     * Deletes an inventory item by ID.
     * 
     * @param id the inventory ID
     */
    void deleteById(Long id);

    /**
     * Counts the total number of inventory items.
     * 
     * @return the total count
     */
    long count();
}
