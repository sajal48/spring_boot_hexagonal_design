package com.sajal.invertory_service.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for quantity adjustment operations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuantityAdjustmentDto {

    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be at least 1")
    @JsonProperty("amount")
    private Integer amount;
}
