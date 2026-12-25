
package com.tomato.tomato_live.dispatch.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;

public record OfferAcceptanceResponse(

        @JsonProperty("assignment_id")
        UUID assignmentId,

        @JsonProperty("offer_id")
        UUID offerId,

        @JsonProperty("order_id")
        UUID orderId,

        @JsonProperty("rider_id")
        UUID riderId,

        RiderAssignmentStatus status,

        @JsonProperty("assigned_at")
        Instant assignedAt

) {
}
