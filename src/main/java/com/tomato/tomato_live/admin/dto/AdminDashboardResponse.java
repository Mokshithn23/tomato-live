
package com.tomato.tomato_live.admin.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AdminDashboardResponse(

        @JsonProperty("total_orders")
        long totalOrders,

        @JsonProperty("delivered_orders")
        long deliveredOrders,

        @JsonProperty("active_orders")
        long activeOrders,

        @JsonProperty("cancelled_orders")
        long cancelledOrders,

        @JsonProperty("total_riders")
        long totalRiders,

        @JsonProperty("online_riders")
        long onlineRiders,

        @JsonProperty("total_restaurants")
        long totalRestaurants,

        @JsonProperty("active_restaurants")
        long activeRestaurants,

        @JsonProperty("active_assignments")
        long activeAssignments

) {
}
