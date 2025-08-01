package com.sajal.invertory_service.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object for creating inventory items.
 * This DTO validates input data and follows clean code principles.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateInventoryRequestDto {

    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name cannot exceed 255 characters")
    @JsonProperty("productName")
    private String productName;

    @NotBlank(message = "SKU is required")
    @Size(max = 100, message = "SKU cannot exceed 100 characters")
    @Pattern(regexp = "^[A-Za-z0-9-_]+$", message = "SKU can only contain alphanumeric characters, hyphens, and underscores")
    @JsonProperty("sku")
    private String sku;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    @JsonProperty("quantity")
    private Integer quantity;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Price must have at most 8 integer digits and 2 decimal places")
    @JsonProperty("price")
    private BigDecimal price;
}
