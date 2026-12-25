
package com.tomato.tomato_live.dispatch.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.common.exception.ForbiddenException;
import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.common.security.ActorAccessService;
import com.tomato.tomato_live.dispatch.dto.OfferAcceptanceResponse;
import com.tomato.tomato_live.dispatch.dto.RiderCapacity;
import com.tomato.tomato_live.dispatch.dto.RiderOfferResponse;
import com.tomato.tomato_live.dispatch.dto.RiderOffersResponse;
import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.entity.RiderOffer;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;
import com.tomato.tomato_live.dispatch.enums.RiderOfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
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
public class RiderOfferService {

    private final RiderOfferRepository riderOfferRepository;
    private final RiderAssignmentRepository riderAssignmentRepository;

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;

    private final ActorAccessService actorAccessService;
    private final RiderCapacityService riderCapacityService;

    private static final Set<RiderAssignmentStatus> ACTIVE_STATUSES =
            Set.of(
                    RiderAssignmentStatus.ASSIGNED,
                    RiderAssignmentStatus.PICKED_UP
            );


    // Retrieve available offers

    @Transactional(readOnly = true)
    public RiderOffersResponse getOffers(UUID riderId) {

        actorAccessService.requireRiderOwnership(riderId);

        List<RiderOfferResponse> offers =
                riderOfferRepository
                        .findByRider_IdAndStatusAndExpiresAtAfterOrderByOfferedAtAsc(
                                riderId,
                                RiderOfferStatus.PENDING,
                                Instant.now()
                        )
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return new RiderOffersResponse(offers);
    }


    // Accept a rider offer

    @Transactional
    public OfferAcceptanceResponse acceptOffer(
            UUID riderId,
            UUID offerId
    ) {

        actorAccessService.requireRiderOwnership(riderId);


        // 1. Find the order associated with the offer

        UUID orderId = riderOfferRepository
                .findOrderIdByOfferId(offerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found")
                );


        // 2. Acquire locks in a consistent order

        Order order = orderRepository
                .findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found")
                );

        Rider rider = riderRepository
                .findByIdForUpdate(riderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Rider not found")
                );

        RiderOffer offer = riderOfferRepository
                .findByIdForUpdate(offerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Offer not found")
                );


        // 3. Validate ownership and active rider

        if (!offer.getRider().getId().equals(riderId)) {

            throw new ForbiddenException(
                    "This offer does not belong to you"
            );
        }

        if (!rider.isActive()) {

            throw new ForbiddenException("Rider is inactive");
        }


        // 4. Handle repeated acceptance requests

        if (offer.getStatus() == RiderOfferStatus.ACCEPTED) {

            RiderAssignment existingAssignment =
                    riderAssignmentRepository
                            .findByOffer_Id(offerId)
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Accepted offer has no assignment"
                                    )
                            );

            return toAcceptanceResponse(existingAssignment);
        }


        // 5. Validate offer and order status

        if (offer.getStatus() != RiderOfferStatus.PENDING) {

            throw new ConflictException(
                    "Offer is no longer available"
            );
        }

        if (order.getStatus() != OrderStatus.READY) {

            throw new ConflictException(
                    "Order is not ready for assignment"
            );
        }

        if (riderAssignmentRepository
                .existsByOrder_IdAndStatusIn(
                        orderId,
                        ACTIVE_STATUSES
                )) {

            throw new ConflictException(
                    "Order is already assigned"
            );
        }


        // 6. Check rider capacity

        RiderCapacity capacity =
                riderCapacityService.getCapacityForUpdate(riderId);

        if (capacity.isOverCapacity()
                || capacity.activeAssignments()
                        >= capacity.maximumCapacity()) {

            throw new ConflictException(
                    "Rider capacity has been reached"
            );
        }


        // 7. Verify expiration after acquiring locks

        Instant now = Instant.now();

        if (!offer.getExpiresAt().isAfter(now)) {

            throw new ConflictException("Offer has expired");
        }


        // 8. Update offer

        offer.setStatus(RiderOfferStatus.ACCEPTED);
        offer.setRespondedAt(now);

        riderOfferRepository.save(offer);


        // 9. Create assignment

        RiderAssignment assignment = new RiderAssignment();

        assignment.setOrder(order);
        assignment.setRider(rider);
        assignment.setOffer(offer);

        assignment.setStatus(RiderAssignmentStatus.ASSIGNED);
        assignment.setAssignedAt(now);

        RiderAssignment savedAssignment =
                riderAssignmentRepository.saveAndFlush(assignment);


        log.info(
                "Rider assigned: orderId={}, riderId={}, offerId={}",
                orderId,
                riderId,
                offerId
        );

        return toAcceptanceResponse(savedAssignment);
    }


    // Entity to offer response

    private RiderOfferResponse toResponse(RiderOffer offer) {

        return new RiderOfferResponse(
                offer.getId(),
                offer.getOrder().getId(),
                offer.getDistanceKm(),
                offer.getOfferedAt(),
                offer.getExpiresAt()
        );
    }


    // Entity to assignment response

    private OfferAcceptanceResponse toAcceptanceResponse(
            RiderAssignment assignment
    ) {

        return new OfferAcceptanceResponse(
                assignment.getId(),
                assignment.getOffer().getId(),
                assignment.getOrder().getId(),
                assignment.getRider().getId(),
                assignment.getStatus(),
                assignment.getAssignedAt()
        );
    }
}
