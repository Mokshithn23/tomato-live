
package com.tomato.tomato_live.order.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tomato.tomato_live.order.enums.OrderStatus;

public record OrderStatusHistoryResponse(

        UUID id,


        @JsonProperty("previous_status")
        OrderStatus previousStatus,


        @JsonProperty("new_status")
        OrderStatus newStatus,


        @JsonProperty("changed_by")
        UUID changedBy,


        String reason,


        @JsonProperty("created_at")
        Instant createdAt

) {
}
