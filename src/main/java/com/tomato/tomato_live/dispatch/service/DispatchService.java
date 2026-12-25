
package com.tomato.tomato_live.dispatch.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.dispatch.dto.DispatchResult;
import com.tomato.tomato_live.dispatch.dto.RiderCandidate;
import com.tomato.tomato_live.dispatch.enums.DispatchOutcome;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchService {

    private final OrderRepository orderRepository;

    private final RiderCandidateService riderCandidateService;

    private final RiderCapacityService riderCapacityService;

    private final OfferCreationService offerCreationService;


    public DispatchResult dispatchOrder(UUID orderId) {

        log.debug(
                "Starting dispatch for orderId={}",
                orderId
        );


        // 1. Preliminary order validation

        Order order = orderRepository
                .findById(orderId)
                .orElse(null);

        if (order == null) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.ORDER_NOT_FOUND
            );
        }

        if (order.getStatus() != OrderStatus.READY) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.ORDER_NOT_READY
            );
        }


        // 2. Find nearby ranked candidates

        List<RiderCandidate> candidates;

        try {

            candidates =
                    riderCandidateService.findCandidates(
                            orderId
                    );

        } catch (ResourceNotFoundException exception) {

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.ORDER_NOT_FOUND
            );
        }


        if (candidates.isEmpty()) {

            log.debug(
                    "No nearby candidates for orderId={}",
                    orderId
            );

            return DispatchResult.of(
                    orderId,
                    DispatchOutcome.NO_AVAILABLE_RIDERS
            );
        }


        // 3. Preliminary capacity filtering

        List<RiderCandidate> availableCandidates =
                riderCapacityService
                        .filterAvailableCandidates(
                                candidates
                        );


        // 4. Attempt offer creation in ranked order

        for (RiderCandidate candidate :
                availableCandidates) {

            DispatchResult result =
                    offerCreationService.tryCreateOffer(

                            orderId,

                            candidate
                    );


            // Offer successfully created and committed

            if (result.isOfferCreated()) {

                log.info(
                        "Dispatch successful: orderId={}, " +
                        "riderId={}, offerId={}",

                        result.orderId(),

                        result.riderId(),

                        result.offerId()
                );

                return result;
            }


            // Rider became unavailable.
            // Try the next ranked candidate.

            if (result.outcome()
                    == DispatchOutcome.RIDER_UNAVAILABLE) {

                continue;
            }


            // Order is no longer eligible for dispatch

            return result;
        }


        // 5. No candidate could accept another offer

        log.debug(
                "No available riders for orderId={}",
                orderId
        );

        return DispatchResult.of(
                orderId,
                DispatchOutcome.NO_AVAILABLE_RIDERS
        );
    }
}
