
package com.tomato.tomato_live.dispatch.dto;

import java.util.UUID;

public record RiderCapacity(

        UUID riderId,

        int maximumCapacity,

        long activeAssignments,

        long pendingOffers

) {

    public long usedCapacity() {

        return activeAssignments + pendingOffers;
    }


    public long availableCapacity() {

        return Math.max(
                0L,
                maximumCapacity - usedCapacity()
        );
    }


    public boolean hasAvailableCapacity() {

        return availableCapacity() > 0;
    }


    public boolean isOverCapacity() {

        return usedCapacity() > maximumCapacity;
    }
}
