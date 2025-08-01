package com.sajal.invertory_service.infrastructure.adapter.out.persistence;

import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.domain.port.out.InventoryRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Repository adapter that implements the secondary port.
 * This adapter bridges the domain layer with the JPA infrastructure
 * following the hexagonal architecture pattern.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryRepositoryAdapter implements InventoryRepositoryPort {

    private final JpaInventoryRepository jpaInventoryRepository;

    @Override
    public Inventory save(Inventory inventory) {
        log.debug("Saving inventory item: {}", inventory.getSku());
        return jpaInventoryRepository.save(inventory);
    }

    @Override
    public Optional<Inventory> findById(Long id) {
        log.debug("Finding inventory by ID: {}", id);
        return jpaInventoryRepository.findById(id);
    }

    @Override
    public Optional<Inventory> findBySku(String sku) {
        log.debug("Finding inventory by SKU: {}", sku);
        return jpaInventoryRepository.findBySku(sku);
    }

    @Override
    public List<Inventory> findAll() {
        log.debug("Finding all inventory items");
        return jpaInventoryRepository.findAll();
    }

    @Override
    public Page<Inventory> findAll(Pageable pageable) {
        log.debug("Finding all inventory items with pagination");
        return jpaInventoryRepository.findAllOrderByCreatedDateDesc(pageable);
    }

    @Override
    public boolean existsById(Long id) {
        log.debug("Checking if inventory exists by ID: {}", id);
        return jpaInventoryRepository.existsById(id);
    }

    @Override
    public boolean existsBySku(String sku) {
        log.debug("Checking if inventory exists by SKU: {}", sku);
        return jpaInventoryRepository.existsBySku(sku);
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Deleting inventory by ID: {}", id);
        jpaInventoryRepository.deleteById(id);
    }

    @Override
    public long count() {
        log.debug("Counting total inventory items");
        return jpaInventoryRepository.count();
    }
}
