
package com.tomato.tomato_live.tracking.service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.auth.security.SecurityUtils;

import com.tomato.tomato_live.common.exception.ForbiddenException;
import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.common.security.ActorAccessService;

import com.tomato.tomato_live.config.LocationProperties;

import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;

import com.tomato.tomato_live.location.dto.RiderLocation;
import com.tomato.tomato_live.location.repository.RiderLocationRepository;

import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;

import com.tomato.tomato_live.tracking.dto.TrackingResponse;
import com.tomato.tomato_live.tracking.util.DistanceUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrackingService {

    private final OrderRepository orderRepository;

    private final RiderAssignmentRepository riderAssignmentRepository;

    private final RiderLocationRepository riderLocationRepository;

    private final ActorAccessService actorAccessService;

    private final LocationProperties locationProperties;


    private static final Set<RiderAssignmentStatus>
            ACTIVE_ASSIGNMENT_STATUSES = Set.of(
                    RiderAssignmentStatus.ASSIGNED,
                    RiderAssignmentStatus.PICKED_UP
            );


    @Transactional(readOnly = true)
    public TrackingResponse trackOrder(UUID orderId) {

        // Step 1: Retrieve order

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        )
                );


        // Step 2: Validate access

        validateAccess(order);


        // Step 3: Handle completed or cancelled orders

        if (order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.CANCELLED) {

            return withoutAssignment(order);
        }


        // Step 4: Find active rider assignment

        RiderAssignment assignment =
                riderAssignmentRepository
                        .findByOrder_IdAndStatusIn(
                                orderId,
                                ACTIVE_ASSIGNMENT_STATUSES
                        )
                        .orElse(null);


        if (assignment == null) {

            return withoutAssignment(order);
        }


        UUID riderId = assignment.getRider().getId();


        // Step 5: Retrieve latest rider location

        RiderLocation location =
                riderLocationRepository
                        .findLocation(riderId)
                        .orElse(null);


        // Step 6: Determine next destination

        boolean pickedUp =
                assignment.getStatus()
                        == RiderAssignmentStatus.PICKED_UP;


        double destinationLatitude = pickedUp
                ? order.getDeliveryLatitude()
                : order.getRestaurant().getLatitude();


        double destinationLongitude = pickedUp
                ? order.getDeliveryLongitude()
                : order.getRestaurant().getLongitude();


        // Step 7: Check rider location freshness

        Instant cutoff = Instant.now().minusSeconds(
                locationProperties.offlineThresholdSeconds()
        );


        boolean online = location != null
                && !location.updatedAt().isBefore(cutoff);


        // Step 8: Calculate distance and ETA

        Double distanceKm = null;

        Long etaMinutes = null;


        if (online) {

            double actualDistance =
                    DistanceUtil.calculateDistanceKm(
                            location.latitude(),
                            location.longitude(),
                            destinationLatitude,
                            destinationLongitude
                    );


            etaMinutes =
                    DistanceUtil.calculateEtaMinutes(
                            actualDistance
                    );


            distanceKm =
                    Math.round(actualDistance * 100.0)
                            / 100.0;
        }


        // Step 9: Generate tracking message

        String message;

        if (!online) {

            message = "Rider location temporarily unavailable";

        } else if (pickedUp) {

            message = "Your order is on the way";

        } else {

            message = "Rider is heading to the restaurant";
        }


        // Step 10: Return tracking response

        return new TrackingResponse(
                order.getId(),
                order.getStatus(),
                riderId,
                assignment.getStatus(),

                location != null
                        ? location.latitude()
                        : null,

                location != null
                        ? location.longitude()
                        : null,

                online,

                destinationLatitude,
                destinationLongitude,

                distanceKm,
                etaMinutes,

                location != null
                        ? location.updatedAt()
                        : null,

                message
        );
    }


    private void validateAccess(Order order) {

        switch (SecurityUtils.getCurrentRole()) {

            case ADMIN -> {
                // Admin can track any order
            }

            case CUSTOMER ->
                    actorAccessService.requireCustomerOwnership(
                            order.getCustomer().getId()
                    );

            default ->
                    throw new ForbiddenException(
                            "You are not allowed to track this order"
                    );
        }
    }


    private TrackingResponse withoutAssignment(Order order) {

        String message = switch (order.getStatus()) {

            case PLACED ->
                    "Waiting for restaurant confirmation";

            case ACCEPTED ->
                    "Restaurant is preparing your order";

            case READY ->
                    "Searching for a delivery rider";

            case PICKED_UP ->
                    "Rider assignment unavailable";

            case DELIVERED ->
                    "Order delivered successfully";

            case CANCELLED ->
                    "Order has been cancelled";
        };


        return new TrackingResponse(
                order.getId(),
                order.getStatus(),
                null,
                null,
                null,
                null,
                false,
                null,
                null,
                null,
                null,
                null,
                message
        );
    }
}
