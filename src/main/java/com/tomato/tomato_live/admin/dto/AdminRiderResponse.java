
package com.tomato.tomato_live.admin.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AdminRiderResponse(

        @JsonProperty("rider_id")
        UUID riderId,

        String name,

        String phone,

        int capacity,

        boolean active,

        boolean online

) {
}
