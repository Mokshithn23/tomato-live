
package com.tomato.tomato_live.order.dto;

import com.tomato.tomato_live.order.enums.OrderStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateOrderStatusRequest(

        @NotNull(message = "Order status is required")
        OrderStatus status,


        @Size(
                max = 500,
                message = "Reason cannot exceed 500 characters"
        )
        String reason

) {
}
