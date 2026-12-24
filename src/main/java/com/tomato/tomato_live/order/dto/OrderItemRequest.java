
package com.tomato.tomato_live.order.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(

        @JsonProperty("item_name")
        @NotBlank(message = "Item name is required")
        @Size(
                max = 150,
                message = "Item name cannot exceed 150 characters"
        )
        String itemName,


        @NotNull(message = "Quantity is required")
        @Min(
                value = 1,
                message = "Quantity must be at least 1"
        )
        @Max(
                value = 100,
                message = "Quantity cannot exceed 100"
        )
        Integer quantity,


        @JsonProperty("unit_price")
        @NotNull(message = "Unit price is required")
        @DecimalMin(
                value = "0.00",
                message = "Unit price cannot be negative"
        )
        @Digits(
                integer = 8,
                fraction = 2,
                message = "Invalid unit price format"
        )
        BigDecimal unitPrice

) {
}
