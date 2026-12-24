
package com.tomato.tomato_live.outbox.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OrderReadyEvent(

        @JsonProperty("order_id")
        UUID orderId

) {
}
