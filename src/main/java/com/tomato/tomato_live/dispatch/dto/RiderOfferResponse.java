
package com.tomato.tomato_live.dispatch.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RiderOfferResponse(

        @JsonProperty("offer_id")
        UUID offerId,

        @JsonProperty("order_id")
        UUID orderId,

        @JsonProperty("distance_km")
        double distanceKm,

        @JsonProperty("offered_at")
        Instant offeredAt,

        @JsonProperty("expires_at")
        Instant expiresAt

) {
}
