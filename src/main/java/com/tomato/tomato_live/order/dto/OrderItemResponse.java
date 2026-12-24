
package com.tomato.tomato_live.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrderItemResponse(

        UUID id,

        @JsonProperty("item_name")
        String itemName,

        int quantity,

        @JsonProperty("unit_price")
        BigDecimal unitPrice,

        BigDecimal subtotal

) {
}
