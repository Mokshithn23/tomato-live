
package com.tomato.tomato_live.tracking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;

import java.time.Instant;
import java.util.UUID;

public record TrackingResponse(

        @JsonProperty("order_id")
        UUID orderId,

        @JsonProperty("order_status")
        OrderStatus orderStatus,

        @JsonProperty("rider_id")
        UUID riderId,

        @JsonProperty("assignment_status")
        RiderAssignmentStatus assignmentStatus,

        @JsonProperty("rider_latitude")
        Double riderLatitude,

        @JsonProperty("rider_longitude")
        Double riderLongitude,

        @JsonProperty("rider_online")
        boolean riderOnline,

        @JsonProperty("destination_latitude")
        Double destinationLatitude,

        @JsonProperty("destination_longitude")
        Double destinationLongitude,

        @JsonProperty("distance_km")
        Double distanceKm,

        @JsonProperty("eta_minutes")
        Long etaMinutes,

        @JsonProperty("location_updated_at")
        Instant locationUpdatedAt,

        String message

) {
}
