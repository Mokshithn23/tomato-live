
package com.tomato.tomato_live.eval.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EvalActorsRequest(

        @NotNull(message = "Rider count is required")
        @Min(0)
        @Max(1000)
        Integer riders,

        @NotNull(message = "Restaurant count is required")
        @Min(0)
        @Max(1000)
        Integer restaurants,

        @NotNull(message = "Customer count is required")
        @Min(0)
        @Max(1000)
        Integer customers,

        @Valid
        @NotNull(message = "Near location is required")
        NearLocation near,

        @JsonProperty("rider_capacity")
        @NotNull(message = "Rider capacity is required")
        @Min(1)
        @Max(10)
        Integer riderCapacity

) {
}
