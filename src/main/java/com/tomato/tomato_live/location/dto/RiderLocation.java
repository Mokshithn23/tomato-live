
package com.tomato.tomato_live.location.dto;

import java.time.Instant;
import java.util.UUID;

public record RiderLocation(

        UUID riderId,

        double latitude,

        double longitude,

        Instant updatedAt

) {
}
