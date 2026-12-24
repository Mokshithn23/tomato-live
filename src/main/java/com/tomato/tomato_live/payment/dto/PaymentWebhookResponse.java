
package com.tomato.tomato_live.payment.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tomato.tomato_live.payment.enums.PaymentStatus;

public record PaymentWebhookResponse(

        @JsonProperty("event_id")
        String eventId,

        @JsonProperty("order_id")
        UUID orderId,

        @JsonProperty("payment_status")
        PaymentStatus paymentStatus,

        boolean processed,

        boolean duplicate

) {
}
