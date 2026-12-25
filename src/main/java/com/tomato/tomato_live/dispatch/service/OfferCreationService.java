
package com.tomato.tomato_live.dispatch.service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.config.DispatchProperties;
import com.tomato.tomato_live.dispatch.dto.DispatchResult;
import com.tomato.tomato_live.dispatch.dto.RiderCandidate;
import com.tomato.tomato_live.dispatch.dto.RiderCapacity;
import com.tomato.tomato_live.dispatch.entity.RiderOffer;
import com.tomato.tomato_live.dispatch.enums.DispatchOutcome;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;
import com.tomato.tomato_live.dispatch.enums.RiderOfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
import com.tomato.tomato_live.location.service.RiderPresenceService;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferCreationService {

    private static final Set<RiderAssignmentStatus>
            ACTIVE_ASSIGNMENT_STATUSES = Set.of(

                    RiderAssignmentStatus.ASSIGNED,

                    RiderAssignmentStatus.PICKED_UP
            );


    private final OrderRepository orderRepository;

    private final RiderRepository riderRepository;

    private final RiderOfferRepository riderOfferRepository;

    private final RiderAssignmentRepository
            riderAssignmentRepository;

    private final RiderCapacityService riderCapacityService;

    private final RiderPresenceService riderPresenceService;

    private final DispatchProperties dispatchProperties;


    @Transactional
    public DispatchResult tryCreateOffer(

            UUID orderId,

            RiderCandidate candidate
    ) {

        // 1. Lock the order

        Order order = orderRepository
                .findByIdForUpdate(orderId)
                .orElse(null);

        if (order == null) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.ORDER_NOT_FOUND
            );
        }


        // 2. Validate order status

        if (order.getStatus() != OrderStatus.READY) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.ORDER_NOT_READY
            );
        }


        // 3. Check existing assignments

        boolean alreadyAssigned =
                riderAssignmentRepository
                        .existsByOrder_IdAndStatusIn(

                                orderId,

                                ACTIVE_ASSIGNMENT_STATUSES
                        );

        boolean acceptedOfferExists =
                riderOfferRepository
                        .existsByOrder_IdAndStatus(

                                orderId,

                                RiderOfferStatus.ACCEPTED
                        );

        if (alreadyAssigned || acceptedOfferExists) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.ALREADY_ASSIGNED
            );
        }


        // 4. Prevent multiple pending offers

        boolean pendingOfferExists =
                riderOfferRepository
                        .existsByOrder_IdAndStatus(

                                orderId,

                                RiderOfferStatus.PENDING
                        );

        if (pendingOfferExists) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.PENDING_OFFER_EXISTS
            );
        }


        // 5. Lock the candidate rider

        Rider rider = riderRepository
                .findByIdForUpdate(
                        candidate.riderId()
                )
                .orElse(null);

        if (rider == null || !rider.isActive()) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.RIDER_UNAVAILABLE
            );
        }


        // 6. Recheck online status

        if (!riderPresenceService.isRiderOnline(
                rider.getId()
        )) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.RIDER_UNAVAILABLE
            );
        }


        // 7. Recalculate capacity under the rider lock

        RiderCapacity capacity =
                riderCapacityService.getCapacityForUpdate(
                        rider.getId()
                );

        if (!capacity.hasAvailableCapacity()) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.RIDER_UNAVAILABLE
            );
        }


        // 8. Calculate next attempt number

        int nextAttemptNumber =
                riderOfferRepository
                        .findFirstByOrder_IdOrderByAttemptNumberDesc(
                                orderId
                        )
                        .map(offer ->
                                offer.getAttemptNumber() + 1
                        )
                        .orElse(1);


        // 9. Calculate offer timestamps

        Instant now = Instant.now();

        Instant expiresAt = now.plusSeconds(

                dispatchProperties.offerTimeoutSeconds()
        );


        // 10. Create the offer

        RiderOffer offer = new RiderOffer();

        offer.setOrder(order);

        offer.setRider(rider);

        offer.setStatus(RiderOfferStatus.PENDING);

        offer.setDistanceKm(candidate.distanceKm());

        offer.setAttemptNumber(nextAttemptNumber);

        offer.setOfferedAt(now);

        offer.setExpiresAt(expiresAt);


        // 11. Persist and flush the offer

        RiderOffer savedOffer =
                riderOfferRepository.saveAndFlush(offer);


        log.debug(
                "Offer prepared: offerId={}, orderId={}, " +
                "riderId={}, attempt={}, expiresAt={}",

                savedOffer.getId(),

                orderId,

                rider.getId(),

                nextAttemptNumber,

                expiresAt
        );


        // 12. Return dispatch result

        return DispatchResult.created(

                orderId,

                savedOffer.getId(),

                rider.getId(),

                expiresAt
        );
    }
}
