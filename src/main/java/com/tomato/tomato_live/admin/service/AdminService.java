
package com.tomato.tomato_live.admin.service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.admin.dto.AdminDashboardResponse;
import com.tomato.tomato_live.admin.dto.AdminOrderResponse;
import com.tomato.tomato_live.admin.dto.AdminRiderResponse;
import com.tomato.tomato_live.admin.dto.AdminRestaurantResponse;

import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.common.security.ActorAccessService;

import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;
import com.tomato.tomato_live.dispatch.enums.RiderOfferStatus;
import com.tomato.tomato_live.dispatch.repository.RiderAssignmentRepository;
import com.tomato.tomato_live.dispatch.repository.RiderOfferRepository;

import com.tomato.tomato_live.location.repository.RiderLocationRepository;

import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderRepository;

import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;

import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrderRepository orderRepository;
    private final RiderRepository riderRepository;
    private final RestaurantRepository restaurantRepository;
    private final RiderAssignmentRepository riderAssignmentRepository;
    private final RiderOfferRepository riderOfferRepository;
    private final RiderLocationRepository riderLocationRepository;
    private final ActorAccessService actorAccessService;


    private static final Set<OrderStatus>
            ACTIVE_ORDER_STATUSES = Set.of(
                    OrderStatus.PLACED,
                    OrderStatus.ACCEPTED,
                    OrderStatus.READY,
                    OrderStatus.PICKED_UP
            );


    private static final Set<RiderAssignmentStatus>
            ACTIVE_ASSIGNMENT_STATUSES = Set.of(
                    RiderAssignmentStatus.ASSIGNED,
                    RiderAssignmentStatus.PICKED_UP
            );


    // 1. Admin dashboard

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {

        actorAccessService.requireAdmin();

        long totalOrders = orderRepository.count();

        long deliveredOrders =
                orderRepository.countByStatus(
                        OrderStatus.DELIVERED
                );

        long activeOrders =
                orderRepository.countByStatusIn(
                        ACTIVE_ORDER_STATUSES
                );

        long cancelledOrders =
                orderRepository.countByStatus(
                        OrderStatus.CANCELLED
                );

        long totalRiders = riderRepository.count();

        long onlineRiders =
                riderLocationRepository.countOnlineRiders(
                        riderRepository.findActiveRiderIds()
                );

        long totalRestaurants =
                restaurantRepository.count();

        long activeRestaurants =
                restaurantRepository.countByActiveTrue();

        long activeAssignments =
                riderAssignmentRepository.countByStatusIn(
                        ACTIVE_ASSIGNMENT_STATUSES
                );

        return new AdminDashboardResponse(
                totalOrders,
                deliveredOrders,
                activeOrders,
                cancelledOrders,
                totalRiders,
                onlineRiders,
                totalRestaurants,
                activeRestaurants,
                activeAssignments
        );
    }


    // 2. List orders

    @Transactional(readOnly = true)
    public Page<AdminOrderResponse> getOrders(
            OrderStatus status,
            Pageable pageable
    ) {

        actorAccessService.requireAdmin();

        Page<Order> orders;

        if (status == null) {

            orders = orderRepository.findAll(pageable);

        } else {

            orders = orderRepository.findByStatus(
                    status,
                    pageable
            );
        }

        return orders.map(this::toOrderResponse);
    }


    // 3. List riders

    @Transactional(readOnly = true)
    public Page<AdminRiderResponse> getRiders(
            Pageable pageable
    ) {

        actorAccessService.requireAdmin();

        return riderRepository.findAll(pageable)
                .map(this::toRiderResponse);
    }


    // 4. List restaurants

    @Transactional(readOnly = true)
    public Page<AdminRestaurantResponse> getRestaurants(
            Pageable pageable
    ) {

        actorAccessService.requireAdmin();

        return restaurantRepository.findAll(pageable)
                .map(this::toRestaurantResponse);
    }


    // 5. Activate or deactivate rider

    @Transactional
    public AdminRiderResponse updateRiderStatus(
            UUID riderId,
            boolean active
    ) {

        actorAccessService.requireAdmin();

        Rider rider = riderRepository
                .findByIdForUpdate(riderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider not found"
                        )
                );

        if (!active) {

            long activeAssignments =
                    riderAssignmentRepository
                            .countByRider_IdAndStatusIn(
                                    riderId,
                                    ACTIVE_ASSIGNMENT_STATUSES
                            );

            if (activeAssignments > 0) {

                throw new ConflictException(
                        "Cannot deactivate rider with active assignments"
                );
            }

            long pendingOffers =
                    riderOfferRepository
                            .countByRider_IdAndStatusAndExpiresAtAfter(
                                    riderId,
                                    RiderOfferStatus.PENDING,
                                    Instant.now()
                            );

            if (pendingOffers > 0) {

                throw new ConflictException(
                        "Cannot deactivate rider with pending offers"
                );
            }
        }

        rider.setActive(active);

        Rider savedRider = riderRepository.save(rider);

        return toRiderResponse(savedRider);
    }


    // 6. Activate or deactivate restaurant

    @Transactional
    public AdminRestaurantResponse updateRestaurantStatus(
            UUID restaurantId,
            boolean active
    ) {

        actorAccessService.requireAdmin();

        Restaurant restaurant = restaurantRepository
                .findByIdForUpdate(restaurantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found"
                        )
                );

        if (!active) {

            boolean hasActiveOrders =
                    orderRepository
                            .existsByRestaurant_IdAndStatusIn(
                                    restaurantId,
                                    ACTIVE_ORDER_STATUSES
                            );

            if (hasActiveOrders) {

                throw new ConflictException(
                        "Cannot deactivate restaurant with active orders"
                );
            }
        }

        restaurant.setActive(active);

        Restaurant savedRestaurant =
                restaurantRepository.save(restaurant);

        return toRestaurantResponse(savedRestaurant);
    }


    // 7. Convert Order entity to DTO

    private AdminOrderResponse toOrderResponse(
            Order order
    ) {

        return new AdminOrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getRestaurant().getId(),
                order.getStatus(),
                order.getTotal(),
                order.getCreatedAt()
        );
    }


    // 8. Convert Rider entity to DTO

    private AdminRiderResponse toRiderResponse(
            Rider rider
    ) {

        boolean online = rider.isActive()
                && riderLocationRepository.isOnline(
                        rider.getId()
                );

        return new AdminRiderResponse(
                rider.getId(),
                rider.getUser().getFullName(),
                rider.getPhone(),
                rider.getCapacity(),
                rider.isActive(),
                online
        );
    }


    // 9. Convert Restaurant entity to DTO

    private AdminRestaurantResponse toRestaurantResponse(
            Restaurant restaurant
    ) {

        return new AdminRestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getLatitude(),
                restaurant.getLongitude(),
                restaurant.isActive()
        );
    }
}
