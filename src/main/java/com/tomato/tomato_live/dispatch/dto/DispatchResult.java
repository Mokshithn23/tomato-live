
package com.tomato.tomato_live.dispatch.dto;

import java.time.Instant;
import java.util.UUID;

import com.tomato.tomato_live.dispatch.enums.DispatchOutcome;

public record DispatchResult(

        UUID orderId,

        DispatchOutcome outcome,

        UUID offerId,

        UUID riderId,

        Instant expiresAt

) {

    public static DispatchResult of(
            UUID orderId,
            DispatchOutcome outcome
    ) {

        return new DispatchResult(

                orderId,

                outcome,

                null,

                null,

                null
        );
    }


    public static DispatchResult created(
            UUID orderId,
            UUID offerId,
            UUID riderId,
            Instant expiresAt
    ) {

        return new DispatchResult(

                orderId,

                DispatchOutcome.OFFER_CREATED,

                offerId,

                riderId,

                expiresAt
        );
    }


    public boolean isOfferCreated() {

        return outcome == DispatchOutcome.OFFER_CREATED;
    }
}
