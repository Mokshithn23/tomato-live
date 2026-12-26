
package com.tomato.tomato_live.admin.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tomato.tomato_live.order.enums.OrderStatus;

public record AdminOrderResponse(

        @JsonProperty("order_id")
        UUID orderId,

        @JsonProperty("customer_id")
        UUID customerId,

        @JsonProperty("restaurant_id")
        UUID restaurantId,

        OrderStatus status,

        @JsonProperty("total_amount")
        BigDecimal totalAmount,

        @JsonProperty("created_at")
        Instant createdAt

) {
}
