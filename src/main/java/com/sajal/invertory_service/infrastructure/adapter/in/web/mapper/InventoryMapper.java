package com.sajal.invertory_service.infrastructure.adapter.in.web.mapper;

import com.sajal.invertory_service.domain.model.Inventory;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.CreateInventoryRequestDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.InventoryResponseDto;
import com.sajal.invertory_service.infrastructure.adapter.in.web.dto.UpdateInventoryRequestDto;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper class for converting between DTOs and domain entities.
 * This follows the Single Responsibility Principle by handling only mapping logic.
 */
@Component
public class InventoryMapper {

    /**
     * Converts CreateInventoryRequestDto to Inventory domain entity.
     * 
     * @param requestDto the request DTO
     * @return the domain entity
     */
    public Inventory toDomain(CreateInventoryRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        return Inventory.builder()
                .productName(requestDto.getProductName())
                .sku(requestDto.getSku())
                .quantity(requestDto.getQuantity())
                .price(requestDto.getPrice())
                .build();
    }

    /**
     * Converts UpdateInventoryRequestDto to Inventory domain entity.
     * 
     * @param requestDto the request DTO
     * @return the domain entity
     */
    public Inventory toDomain(UpdateInventoryRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        return Inventory.builder()
                .productName(requestDto.getProductName())
                .sku(requestDto.getSku())
                .quantity(requestDto.getQuantity())
                .price(requestDto.getPrice())
                .build();
    }

    /**
     * Converts Inventory domain entity to InventoryResponseDto.
     * 
     * @param inventory the domain entity
     * @return the response DTO
     */
    public InventoryResponseDto toResponseDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        return InventoryResponseDto.builder()
                .id(inventory.getId())
                .productName(inventory.getProductName())
                .sku(inventory.getSku())
                .quantity(inventory.getQuantity())
                .price(inventory.getPrice())
                .createdDate(inventory.getCreatedDate())
                .lastUpdatedDate(inventory.getLastUpdatedDate())
                .version(inventory.getVersion())
                .inStock(inventory.isInStock())
                .build();
    }

    /**
     * Converts a list of Inventory domain entities to a list of InventoryResponseDto.
     * 
     * @param inventoryList the list of domain entities
     * @return the list of response DTOs
     */
    public List<InventoryResponseDto> toResponseDtoList(List<Inventory> inventoryList) {
        if (inventoryList == null) {
            return null;
        }

        return inventoryList.stream()
                .map(this::toResponseDto)
                .toList();
    }
}
