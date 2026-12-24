
package com.tomato.tomato_live.order.service;

import org.springframework.stereotype.Service;

import com.tomato.tomato_live.auth.security.AuthenticatedUser;
import com.tomato.tomato_live.auth.security.SecurityUtils;
import com.tomato.tomato_live.common.exception.ForbiddenException;
import com.tomato.tomato_live.common.security.ActorAccessService;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderTransitionAccessService {

    private final ActorAccessService actorAccessService;


    public void validateTransitionAccess(
            Order order,
            OrderStatus targetStatus
    ) {

        switch (targetStatus) {

            case ACCEPTED, READY ->

                actorAccessService.requireRestaurantOwnership(
                        order.getRestaurant().getId()
                );


            case CANCELLED ->

                validateCancellationAccess(order);


            case PICKED_UP, DELIVERED ->

                throw new ForbiddenException(
                        "Rider assignment is required " +
                        "for this status transition"
                );


            case PLACED ->

                throw new ForbiddenException(
                        "Orders cannot be moved back to PLACED"
                );
        }
    }


    private void validateCancellationAccess(Order order) {

        AuthenticatedUser actor =
                SecurityUtils.getCurrentUser();


        switch (actor.role()) {

            case CUSTOMER ->

                actorAccessService.requireCustomerOwnership(
                        order.getCustomer().getId()
                );


            case RESTAURANT ->

                actorAccessService.requireRestaurantOwnership(
                        order.getRestaurant().getId()
                );


            case ADMIN ->

                actorAccessService.requireAdmin();


            case RIDER ->

                throw new ForbiddenException(
                        "Riders cannot cancel orders"
                );
        }
    }
}
