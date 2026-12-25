
package com.tomato.tomato_live.location.dto;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RiderLocationResponse(

        @JsonProperty("rider_id")
        UUID riderId,

        double lat,

        double lng,

        boolean online,

        boolean updated,

        @JsonProperty("updated_at")
        Instant updatedAt

) {
}
