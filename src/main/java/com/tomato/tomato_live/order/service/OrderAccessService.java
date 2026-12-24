
package com.tomato.tomato_live.order.service;

import com.tomato.tomato_live.auth.security.AuthenticatedUser;
import com.tomato.tomato_live.auth.security.SecurityUtils;

import com.tomato.tomato_live.common.exception.ForbiddenException;
import com.tomato.tomato_live.common.security.ActorAccessService;

import com.tomato.tomato_live.order.entity.Order;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderAccessService {

    private final ActorAccessService actorAccessService;


    public void validateReadAccess(Order order) {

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


            case RIDER ->

                throw new ForbiddenException(
                        "Rider access requires an assigned order"
                );


            case ADMIN ->

                actorAccessService.requireAdmin();
        }
    }
}
