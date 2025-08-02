package com.sajal.invertory_service.infrastructure.adapter.in.web.controller;

import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.domain.port.in.InventoryServicePort;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.CreateInventoryRequestDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.InventoryResponseDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.QuantityAdjustmentDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.UpdateInventoryRequestDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.mapper.InventoryMapper;
import com.sajal.invertory_service.infrastructure.adapter.in.web.response.CustomApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for inventory operations.
 * This is the primary adapter that handles HTTP requests and delegates to the domain service.
 * Following the hexagonal architecture pattern and clean code principles.
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryServicePort inventoryServicePort;
    private final InventoryMapper inventoryMapper;

    /**
     * Creates a new inventory item.
     * 
     * @param requestDto the inventory creation request
     * @return the created inventory item
     */
    @PostMapping
    public ResponseEntity<CustomApiResponse<InventoryResponseDto>> createInventory(
            @Valid @RequestBody CreateInventoryRequestDto requestDto) {
        
        log.info("Creating inventory item with SKU: {}", requestDto.getSku());
        
        Inventory inventory = inventoryMapper.toDomain(requestDto);
        Inventory createdInventory = inventoryServicePort.createInventory(inventory);
        InventoryResponseDto responseDto = inventoryMapper.toResponseDto(createdInventory);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("ETag", String.valueOf(createdInventory.getVersion()))
                .body(CustomApiResponse.success(responseDto));
    }

    /**
     * Retrieves all inventory items with optional pagination.
     * 
     * @param page the page number (default: 0)
     * @param size the page size (default: 20)
     * @param sort the sort field and direction (default: "createdDate,desc")
     * @return list of inventory items or paginated response
     */
    @GetMapping
    public ResponseEntity<CustomApiResponse<Object>> getAllInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdDate,desc") String sort) {
        
        log.info("Retrieving inventory items - page: {}, size: {}, sort: {}", page, size, sort);
        
        if (page == 0 && size == 20 && sort.equals("createdDate,desc") && 
            inventoryServicePort.getTotalCount() <= 20) {
            // Simple case: return all items without pagination metadata
            List<Inventory> inventoryList = inventoryServicePort.getAllInventory();
            List<InventoryResponseDto> responseDtoList = inventoryMapper.toResponseDtoList(inventoryList);
            return ResponseEntity.ok(CustomApiResponse.success(responseDtoList));
        }
        
        // Parse sort parameter
        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc") 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
        Page<Inventory> inventoryPage = inventoryServicePort.getAllInventory(pageable);
        
        List<InventoryResponseDto> responseDtoList = inventoryMapper.toResponseDtoList(inventoryPage.getContent());
        
        // Create paginated response
        Map<String, Object> paginatedResponse = new HashMap<>();
        paginatedResponse.put("content", responseDtoList);
        paginatedResponse.put("totalElements", inventoryPage.getTotalElements());
        paginatedResponse.put("totalPages", inventoryPage.getTotalPages());
        paginatedResponse.put("pageNumber", inventoryPage.getNumber());
        paginatedResponse.put("pageSize", inventoryPage.getSize());
        paginatedResponse.put("last", inventoryPage.isLast());
        paginatedResponse.put("first", inventoryPage.isFirst());
        
        return ResponseEntity.ok(CustomApiResponse.success(paginatedResponse));
    }

    /**
     * Retrieves an inventory item by ID.
     * 
     * @param id the inventory ID
     * @return the inventory item
     */
    @GetMapping("/{id}")
    public ResponseEntity<CustomApiResponse<InventoryResponseDto>> getInventoryById(@PathVariable Long id) {
        log.info("Retrieving inventory item with ID: {}", id);
        
        Inventory inventory = inventoryServicePort.getInventoryById(id);
        InventoryResponseDto responseDto = inventoryMapper.toResponseDto(inventory);
        
        return ResponseEntity.ok()
                .header("ETag", String.valueOf(inventory.getVersion()))
                .body(CustomApiResponse.success(responseDto));
    }

    /**
     * Updates an existing inventory item.
     * 
     * @param id the inventory ID
     * @param requestDto the update request
     * @param ifMatch the If-Match header for optimistic locking
     * @return the updated inventory item
     */
    @PutMapping("/{id}")
    public ResponseEntity<CustomApiResponse<InventoryResponseDto>> updateInventory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInventoryRequestDto requestDto,
            @RequestHeader("If-Match") Long ifMatch) {
        
        log.info("Updating inventory item with ID: {}", id);
        
        Inventory updatedInventory = inventoryMapper.toDomain(requestDto);
        Inventory savedInventory = inventoryServicePort.updateInventory(id, updatedInventory, ifMatch);
        InventoryResponseDto responseDto = inventoryMapper.toResponseDto(savedInventory);
        
        return ResponseEntity.ok()
                .header("ETag", String.valueOf(savedInventory.getVersion()))
                .body(CustomApiResponse.success(responseDto));
    }

    /**
     * Reduces inventory quantity.
     * 
     * @param id the inventory ID
     * @param adjustmentDto the quantity adjustment request
     * @return the updated inventory item
     */
    @PostMapping("/{id}/reduce")
    public ResponseEntity<CustomApiResponse<InventoryResponseDto>> reduceQuantity(
            @PathVariable Long id,
            @Valid @RequestBody QuantityAdjustmentDto adjustmentDto) {
        
        log.info("Reducing quantity for inventory ID: {}, amount: {}", id, adjustmentDto.getAmount());
        
        Inventory updatedInventory = inventoryServicePort.reduceInventoryQuantity(id, adjustmentDto.getAmount());
        InventoryResponseDto responseDto = inventoryMapper.toResponseDto(updatedInventory);
        
        return ResponseEntity.ok()
                .header("ETag", String.valueOf(updatedInventory.getVersion()))
                .body(CustomApiResponse.success(responseDto));
    }

    /**
     * Increases inventory quantity.
     * 
     * @param id the inventory ID
     * @param adjustmentDto the quantity adjustment request
     * @return the updated inventory item
     */
    @PostMapping("/{id}/increase")
    public ResponseEntity<CustomApiResponse<InventoryResponseDto>> increaseQuantity(
            @PathVariable Long id,
            @Valid @RequestBody QuantityAdjustmentDto adjustmentDto) {
        
        log.info("Increasing quantity for inventory ID: {}, amount: {}", id, adjustmentDto.getAmount());
        
        Inventory updatedInventory = inventoryServicePort.increaseInventoryQuantity(id, adjustmentDto.getAmount());
        InventoryResponseDto responseDto = inventoryMapper.toResponseDto(updatedInventory);
        
        return ResponseEntity.ok()
                .header("ETag", String.valueOf(updatedInventory.getVersion()))
                .body(CustomApiResponse.success(responseDto));
    }

    /**
     * Deletes an inventory item by ID.
     * 
     * @param id the inventory ID
     * @return success response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomApiResponse<Void>> deleteInventory(@PathVariable Long id) {
        log.info("Deleting inventory item with ID: {}", id);
        
        inventoryServicePort.deleteInventory(id);
        
        return ResponseEntity.ok(CustomApiResponse.success());
    }
}
