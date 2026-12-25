
package com.tomato.tomato_live.location.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record RiderLocationRequest(

        @NotNull(message = "Latitude is required")
        @DecimalMin(
                value = "-85.05112878",
                message = "Latitude is below the supported limit"
        )
        @DecimalMax(
                value = "85.05112878",
                message = "Latitude exceeds the supported limit"
        )
        Double lat,

        @NotNull(message = "Longitude is required")
        @DecimalMin(
                value = "-180.0",
                message = "Longitude must be at least -180"
        )
        @DecimalMax(
                value = "180.0",
                message = "Longitude must not exceed 180"
        )
        Double lng

) {
}
