
package com.tomato.tomato_live.dispatch.dto;

import java.util.UUID;

public record RiderCandidate(

        UUID riderId,

        double distanceKm,

        int capacity,

        boolean previouslyAttempted

) {
}
