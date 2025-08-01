package com.sajal.invertory_service.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for inventory responses.
 * This DTO is used to return inventory data to clients.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponseDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("productName")
    private String productName;

    @JsonProperty("sku")
    private String sku;

    @JsonProperty("quantity")
    private Integer quantity;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("createdDate")
    private LocalDateTime createdDate;

    @JsonProperty("lastUpdatedDate")
    private LocalDateTime lastUpdatedDate;

    @JsonProperty("version")
    private Long version;

    @JsonProperty("inStock")
    private Boolean inStock;
}
