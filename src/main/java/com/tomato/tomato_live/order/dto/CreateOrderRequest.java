
package com.tomato.tomato_live.order.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(

        @JsonProperty("restaurant_id")
        @NotNull(message = "Restaurant ID is required")
        UUID restaurantId,


        @JsonProperty("delivery_address")
        @NotBlank(message = "Delivery address is required")
        @Size(
                max = 500,
                message = "Delivery address cannot exceed 500 characters"
        )
        String deliveryAddress,


        @JsonProperty("delivery_latitude")
        @NotNull(message = "Delivery latitude is required")
        @DecimalMin(
                value = "-90.0",
                message = "Latitude must be at least -90"
        )
        @DecimalMax(
                value = "90.0",
                message = "Latitude cannot exceed 90"
        )
        BigDecimal deliveryLatitude,


        @JsonProperty("delivery_longitude")
        @NotNull(message = "Delivery longitude is required")
        @DecimalMin(
                value = "-180.0",
                message = "Longitude must be at least -180"
        )
        @DecimalMax(
                value = "180.0",
                message = "Longitude cannot exceed 180"
        )
        BigDecimal deliveryLongitude,


        @NotEmpty(message = "At least one order item is required")
        @Size(
                max = 50,
                message = "An order cannot contain more than 50 item entries"
        )
        List<@NotNull @Valid OrderItemRequest> items

) {
}
