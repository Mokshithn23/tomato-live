
package com.tomato.tomato_live.location.dto;

import java.util.UUID;

public record NearbyRider(

        UUID riderId,

        double distanceKm

) {
}
