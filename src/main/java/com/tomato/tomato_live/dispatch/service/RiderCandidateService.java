
package com.tomato.tomato_live.dispatch.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.config.DispatchProperties;
import com.tomato.tomato_live.dispatch.dto.RiderCandidate;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;
import com.tomato.tomato_live.location.dto.NearbyRider;
import com.tomato.tomato_live.location.service.RiderPresenceService;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RiderCandidateService {

    private final OrderRepository orderRepository;

    private final RiderRepository riderRepository;

    private final RiderOfferRepository riderOfferRepository;

    private final RiderPresenceService riderPresenceService;

    private final DispatchProperties dispatchProperties;


    @Transactional(readOnly = true)
    public List<RiderCandidate> findCandidates(UUID orderId) {

        Order order = orderRepository.findById(orderId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        )
                );


        if (order.getStatus() != OrderStatus.READY) {

            return List.of();
        }


        Restaurant restaurant = order.getRestaurant();


        List<NearbyRider> nearbyRiders =
                riderPresenceService.findNearbyOnlineRiders(

                        restaurant.getLatitude(),

                        restaurant.getLongitude(),

                        dispatchProperties.searchRadiusKm()
                );


        if (nearbyRiders.isEmpty()) {

            return List.of();
        }


        List<UUID> nearbyRiderIds = nearbyRiders.stream()

                .map(NearbyRider::riderId)

                .toList();


        Map<UUID, Rider> activeRiders =
                riderRepository
                        .findByIdInAndActiveTrue(nearbyRiderIds)

                        .stream()

                        .collect(
                                Collectors.toMap(
                                        Rider::getId,
                                        Function.identity()
                                )
                        );


        Set<UUID> attemptedRiders = new HashSet<>(

                riderOfferRepository
                        .findAttemptedRiderIds(orderId)
        );


        return nearbyRiders.stream()

                .filter(nearbyRider ->
                        activeRiders.containsKey(
                                nearbyRider.riderId()
                        )
                )

                .map(nearbyRider -> {

                    Rider rider = activeRiders.get(
                            nearbyRider.riderId()
                    );


                    return new RiderCandidate(

                            rider.getId(),

                            nearbyRider.distanceKm(),

                            rider.getCapacity(),

                            attemptedRiders.contains(
                                    rider.getId()
                            )
                    );
                })

                .sorted(
                        Comparator
                                .comparing(
                                        RiderCandidate::previouslyAttempted
                                )
                                .thenComparingDouble(
                                        RiderCandidate::distanceKm
                                )
                                .thenComparing(
                                        RiderCandidate::riderId
                                )
                )

                .toList();
    }
}
