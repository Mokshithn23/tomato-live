
package com.tomato.tomato_live.order.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.auth.entity.User;
import com.tomato.tomato_live.auth.repository.UserRepository;
import com.tomato.tomato_live.auth.security.SecurityUtils;
import com.tomato.tomato_live.common.exception.BadRequestException;
import com.tomato.tomato_live.common.exception.ConflictException;
import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.dto.UpdateOrderStatusRequest;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.mapper.OrderMapper;
import com.tomato.tomato_live.order.repository.OrderItemRepository;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.outbox.service.OutboxEventService;
import com.tomato.tomato_live.payment.entity.Payment;
import com.tomato.tomato_live.payment.enums.PaymentStatus;
import com.tomato.tomato_live.payment.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderStatusService {

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final UserRepository userRepository;

    private final PaymentRepository paymentRepository;

    private final OrderStateMachine orderStateMachine;

    private final OrderTransitionAccessService
            orderTransitionAccessService;

    private final OrderHistoryService orderHistoryService;

    private final OrderMapper orderMapper;

    private final OutboxEventService outboxEventService;


    @Transactional
    public OrderResponse updateStatus(
            UUID orderId,
            UpdateOrderStatusRequest request
    ) {

        
        // Step 1: Lock the order

        Order order = orderRepository
                .findByIdForUpdate(orderId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        )
                );


        OrderStatus previousStatus = order.getStatus();

        OrderStatus targetStatus = request.status();


        // Step 2: Validate actor permissions

        orderTransitionAccessService
                .validateTransitionAccess(
                        order,
                        targetStatus
                );


        // Step 3: Validate state transition

        orderStateMachine.validateTransition(
                previousStatus,
                targetStatus
        );


        // Step 4: Lock associated payment

        Payment payment = paymentRepository
                .findByOrderIdForUpdate(orderId)

                .orElseThrow(() ->
                        new IllegalStateException(
                                "Payment record missing for order"
                        )
                );


        // Step 5: Validate business rules

        validateBusinessRules(
                targetStatus,
                payment,
                request.reason()
        );


        // Step 6: Identify authenticated actor

        User changedBy = userRepository
                .findById(SecurityUtils.getCurrentUserId())

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );


        // Step 7: Update order status

        order.setStatus(targetStatus);


        // Step 8: Update lifecycle timestamps

        applyLifecycleTimestamp(
                order,
                targetStatus,
                request.reason()
        );


        Order savedOrder = orderRepository.save(order);


        // Step 9: Record status history

        orderHistoryService.recordStatusChange(
                savedOrder,
                previousStatus,
                targetStatus,
                changedBy,
                resolveReason(
                        targetStatus,
                        request.reason()
                )
        );

        if (targetStatus == OrderStatus.READY) {
        outboxEventService.createOrderReadyEvent(
                        savedOrder.getId()
                );
        }

        orderRepository.flush();
        
        // Step 10: Return updated order

        List<OrderItem> items =
                orderItemRepository.findByOrder_Id(orderId);


        return orderMapper.toResponse(
                savedOrder,
                items,
                payment.getStatus().name()
        );
    }


    private void validateBusinessRules(
            OrderStatus targetStatus,
            Payment payment,
            String reason
    ) {

        if (targetStatus == OrderStatus.ACCEPTED
                && payment.getStatus()
                != PaymentStatus.SUCCEEDED) {

            throw new ConflictException(
                    "Order cannot be accepted before " +
                    "successful payment"
            );
        }


        if (targetStatus == OrderStatus.CANCELLED
                && (reason == null || reason.isBlank())) {

            throw new BadRequestException(
                    "Cancellation reason is required"
            );
        }
    }


    private void applyLifecycleTimestamp(
            Order order,
            OrderStatus targetStatus,
            String reason
    ) {

        Instant now = Instant.now();


        switch (targetStatus) {

            case ACCEPTED ->

                order.setAcceptedAt(now);


            case READY ->

                order.setReadyAt(now);


            case PICKED_UP ->

                order.setPickedUpAt(now);


            case DELIVERED ->

                order.setDeliveredAt(now);


            case CANCELLED -> {

                order.setCancelledAt(now);

                order.setCancellationReason(
                        reason.trim()
                );
            }


            case PLACED ->

                throw new IllegalStateException(
                        "Unexpected transition to PLACED"
                );
        }
    }


    private String resolveReason(
            OrderStatus targetStatus,
            String reason
    ) {

        if (reason != null && !reason.isBlank()) {

            return reason.trim();
        }


        return switch (targetStatus) {

            case ACCEPTED ->
                    "Restaurant accepted the order";

            case READY ->
                    "Order is ready for pickup";

            case PICKED_UP ->
                    "Rider picked up the order";

            case DELIVERED ->
                    "Order delivered successfully";

            case CANCELLED ->
                    "Order cancelled";

            case PLACED ->
                    "Order placed";
        };
    }
}
