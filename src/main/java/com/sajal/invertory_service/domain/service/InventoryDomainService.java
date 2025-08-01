package com.sajal.invertory_service.domain.service;

import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.domain.port.in.InventoryServicePort;
import com.sajal.invertory_service.domain.port.out.InventoryRepositoryPort;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Domain service implementation containing core business logic.
 * This class implements the primary port and uses the secondary port
 * following the Dependency Inversion Principle.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InventoryDomainService implements InventoryServicePort {

    private final InventoryRepositoryPort inventoryRepositoryPort;

    private final MeterRegistry meterRegistry;

    private final RetryTemplate retryTemplate;

    @Override
    @Transactional
    @Timed(value = "inventory.transaction.time", description = "Time taken to process inventory transactions")
    public Inventory createInventory(Inventory inventory) {
        log.info("Creating new inventory item with SKU: {}", inventory.getSku());
        
        meterRegistry.counter("inventory.operation", "type", "create").increment();

        validateInventoryData(inventory);

        if (inventoryRepositoryPort.existsBySku(inventory.getSku())) {
            throw new IllegalStateException("Inventory with SKU " + inventory.getSku() + " already exists");
        }

        Inventory savedInventory = inventoryRepositoryPort.save(inventory);
        log.info("Successfully created inventory item with ID: {}", savedInventory.getId());

        return savedInventory;
    }

    @Override
    public Inventory getInventoryById(Long id) {
        log.debug("Retrieving inventory item with ID: {}", id);

        return inventoryRepositoryPort.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Inventory not found with ID: " + id));
    }

    @Override
    public Inventory getInventoryBySku(String sku) {
        log.debug("Retrieving inventory item with SKU: {}", sku);

        return inventoryRepositoryPort.findBySku(sku)
            .orElseThrow(() -> new EntityNotFoundException("Inventory not found with SKU: " + sku));
    }

    @Override
    public List<Inventory> getAllInventory() {
        log.debug("Retrieving all inventory items");
        return inventoryRepositoryPort.findAll();
    }

    @Override
    public Page<Inventory> getAllInventory(Pageable pageable) {
        log.debug("Retrieving inventory items with pagination: page={}, size={}",
                 pageable.getPageNumber(), pageable.getPageSize());
        return inventoryRepositoryPort.findAll(pageable);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Inventory updateInventory(Long id, Inventory updatedInventory, Long version) {
        log.info("Updating inventory item with ID: {}", id);

        return retryTemplate.execute(context -> {
            Inventory existingInventory = getInventoryById(id);

            // Optimistic locking check
            if (!existingInventory.getVersion().equals(version)) {
                throw new OptimisticLockingFailureException("Inventory has been modified by another transaction");
            }

            validateInventoryData(updatedInventory);

            // Check if SKU is being changed and if new SKU already exists
            if (!existingInventory.getSku().equals(updatedInventory.getSku()) &&
                inventoryRepositoryPort.existsBySku(updatedInventory.getSku())) {
                throw new IllegalStateException("Inventory with SKU " + updatedInventory.getSku() + " already exists");
            }

            // Update fields
            existingInventory.setProductName(updatedInventory.getProductName());
            existingInventory.setSku(updatedInventory.getSku());
            existingInventory.setQuantity(updatedInventory.getQuantity());
            existingInventory.updatePrice(updatedInventory.getPrice());

            Inventory savedInventory = inventoryRepositoryPort.save(existingInventory);
            log.info("Successfully updated inventory item with ID: {}", savedInventory.getId());

            return savedInventory;
        });
    }

    @Override
    @Transactional
    public Inventory reduceInventoryQuantity(Long id, int amount) {
        log.info("Reducing inventory quantity for ID: {}, amount: {}", id, amount);

        Inventory inventory = getInventoryById(id);
        inventory.reduceQuantity(amount);

        Inventory savedInventory = inventoryRepositoryPort.save(inventory);
        log.info("Successfully reduced inventory quantity for ID: {}", id);

        return savedInventory;
    }

    @Override
    @Transactional
    public Inventory increaseInventoryQuantity(Long id, int amount) {
        log.info("Increasing inventory quantity for ID: {}, amount: {}", id, amount);

        Inventory inventory = getInventoryById(id);
        inventory.increaseQuantity(amount);

        Inventory savedInventory = inventoryRepositoryPort.save(inventory);
        log.info("Successfully increased inventory quantity for ID: {}", id);

        return savedInventory;
    }

    @Override
    @Transactional
    public void deleteInventory(Long id) {
        log.info("Deleting inventory item with ID: {}", id);

        if (!inventoryRepositoryPort.existsById(id)) {
            throw new EntityNotFoundException("Inventory not found with ID: " + id);
        }

        inventoryRepositoryPort.deleteById(id);
        log.info("Successfully deleted inventory item with ID: {}", id);
    }

    @Override
    public boolean existsById(Long id) {
        return inventoryRepositoryPort.existsById(id);
    }

    @Override
    public long getTotalCount() {
        return inventoryRepositoryPort.count();
    }

    /**
     * Validates inventory data according to business rules.
     *
     * @param inventory the inventory to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateInventoryData(Inventory inventory) {
        if (inventory.getProductName() == null || inventory.getProductName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }

        if (inventory.getSku() == null || inventory.getSku().trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }

        if (inventory.getQuantity() == null || inventory.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be null or negative");
        }

        if (inventory.getPrice() == null || inventory.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Price cannot be null or negative");
        }
    }
}
