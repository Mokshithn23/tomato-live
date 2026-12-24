
package com.tomato.tomato_live.common.security;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.auth.entity.Role;
import com.tomato.tomato_live.auth.security.AuthenticatedUser;
import com.tomato.tomato_live.auth.security.SecurityUtils;
import com.tomato.tomato_live.common.exception.ForbiddenException;
import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.customer.repository.CustomerRepository;
import com.tomato.tomato_live.restaurant.entity.Restaurant;
import com.tomato.tomato_live.restaurant.repository.RestaurantRepository;
import com.tomato.tomato_live.rider.entity.Rider;
import com.tomato.tomato_live.rider.repository.RiderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActorAccessService {

    private final CustomerRepository customerRepository;

    private final RestaurantRepository restaurantRepository;

    private final RiderRepository riderRepository;


    public Customer getCurrentCustomer() {

        AuthenticatedUser user =
                requireRole(Role.CUSTOMER);

        return customerRepository
                .findByUser_Id(user.userId())
                .orElseThrow(() ->
                        new ForbiddenException(
                                "Customer profile not found"
                        )
                );
    }


    public Restaurant getCurrentRestaurant() {

        AuthenticatedUser user =
                requireRole(Role.RESTAURANT);

        Restaurant restaurant =
                restaurantRepository
                        .findByUser_Id(user.userId())
                        .orElseThrow(() ->
                                new ForbiddenException(
                                        "Restaurant profile not found"
                                )
                        );

        if (!restaurant.isActive()) {

            throw new ForbiddenException(
                    "Restaurant account is inactive"
            );
        }

        return restaurant;
    }


    public Rider getCurrentRider() {

        AuthenticatedUser user =
                requireRole(Role.RIDER);

        Rider rider =
                riderRepository
                        .findByUser_Id(user.userId())
                        .orElseThrow(() ->
                                new ForbiddenException(
                                        "Rider profile not found"
                                )
                        );

        if (!rider.isActive()) {

            throw new ForbiddenException(
                    "Rider account is inactive"
            );
        }

        return rider;
    }


    public UUID getCurrentCustomerId() {

        return getCurrentCustomer().getId();
    }


    public UUID getCurrentRestaurantId() {

        return getCurrentRestaurant().getId();
    }


    public UUID getCurrentRiderId() {

        return getCurrentRider().getId();
    }


    public void requireCustomerOwnership(
            UUID customerId
    ) {

        UUID currentCustomerId =
                getCurrentCustomerId();

        if (!currentCustomerId.equals(customerId)) {

            throw new ForbiddenException(
                    "You cannot access another customer's resource"
            );
        }
    }


    public void requireRestaurantOwnership(
            UUID restaurantId
    ) {

        UUID currentRestaurantId =
                getCurrentRestaurantId();

        if (!currentRestaurantId.equals(restaurantId)) {

            throw new ForbiddenException(
                    "You cannot access another restaurant's resource"
            );
        }
    }


    public void requireRiderOwnership(
            UUID riderId
    ) {

        UUID currentRiderId =
                getCurrentRiderId();

        if (!currentRiderId.equals(riderId)) {

            throw new ForbiddenException(
                    "You cannot access another rider's resource"
            );
        }
    }


    public void requireAdmin() {

        requireRole(Role.ADMIN);
    }


    private AuthenticatedUser requireRole(
            Role requiredRole
    ) {

        AuthenticatedUser user =
                SecurityUtils.getCurrentUser();

        if (user.role() != requiredRole) {

            throw new ForbiddenException(
                    "You do not have the required role"
            );
        }

        return user;
    }
}
