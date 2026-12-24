
package com.tomato.tomato_live.order.service;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.order.enums.OrderStatus;

@Component
public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>>
            ALLOWED_TRANSITIONS = Map.of(

            OrderStatus.PLACED,
            Set.of(
                    OrderStatus.ACCEPTED,
                    OrderStatus.CANCELLED
            ),

            OrderStatus.ACCEPTED,
            Set.of(
                    OrderStatus.READY,
                    OrderStatus.CANCELLED
            ),

            OrderStatus.READY,
            Set.of(
                    OrderStatus.PICKED_UP
            ),

            OrderStatus.PICKED_UP,
            Set.of(
                    OrderStatus.DELIVERED
            ),

            OrderStatus.DELIVERED,
            Set.of(),

            OrderStatus.CANCELLED,
            Set.of()
    );


    public boolean canTransition(
            OrderStatus currentStatus,
            OrderStatus nextStatus
    ) {

        if (currentStatus == null || nextStatus == null) {
            return false;
        }

        return ALLOWED_TRANSITIONS
                .getOrDefault(currentStatus, Set.of())
                .contains(nextStatus);
    }


    public void validateTransition(
            OrderStatus currentStatus,
            OrderStatus nextStatus
    ) {

        if (!canTransition(currentStatus, nextStatus)) {

            throw new ConflictException(
                    "Invalid order status transition from "
                            + currentStatus
                            + " to "
                            + nextStatus
            );
        }
    }


    public boolean isTerminal(OrderStatus status) {

        return status == OrderStatus.DELIVERED
                || status == OrderStatus.CANCELLED;
    }
}
