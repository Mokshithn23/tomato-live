
package com.tomato.tomato_live.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tomato.tomato_live.order.enums.OrderStatus;

public record OrderResponse(

        UUID id,


        @JsonProperty("customer_id")
        UUID customerId,


        @JsonProperty("restaurant_id")
        UUID restaurantId,


        @JsonProperty("restaurant_name")
        String restaurantName,


        OrderStatus status,


        BigDecimal total,


        @JsonProperty("payment_status")
        String paymentStatus,


        @JsonProperty("delivery_address")
        String deliveryAddress,


        @JsonProperty("delivery_latitude")
        double deliveryLatitude,


        @JsonProperty("delivery_longitude")
        double deliveryLongitude,


        List<OrderItemResponse> items,


        @JsonProperty("estimated_delivery_at")
        Instant estimatedDeliveryAt,


        @JsonProperty("accepted_at")
        Instant acceptedAt,


        @JsonProperty("ready_at")
        Instant readyAt,


        @JsonProperty("picked_up_at")
        Instant pickedUpAt,


        @JsonProperty("delivered_at")
        Instant deliveredAt,


        @JsonProperty("cancelled_at")
        Instant cancelledAt,


        @JsonProperty("cancellation_reason")
        String cancellationReason,


        @JsonProperty("created_at")
        Instant createdAt,


        @JsonProperty("updated_at")
        Instant updatedAt

) {
}
