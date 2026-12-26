
package com.tomato.tomato_live.admin.dto;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AdminRestaurantResponse(

        @JsonProperty("restaurant_id")
        UUID restaurantId,

        String name,

        String address,

        double latitude,

        double longitude,

        boolean active

) {
}
