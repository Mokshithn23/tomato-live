
package com.tomato.tomato_live.order.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.common.exception.ResourceNotFoundException;
import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.dto.OrderStatusHistoryResponse;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.mapper.OrderMapper;
import com.tomato.tomato_live.order.repository.OrderItemRepository;
import com.tomato.tomato_live.order.repository.OrderRepository;
import com.tomato.tomato_live.order.repository.OrderStatusHistoryRepository;
import com.tomato.tomato_live.payment.enums.PaymentStatus;
import com.tomato.tomato_live.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderQueryService {

    private final OrderRepository orderRepository;

    private final OrderItemRepository orderItemRepository;

    private final OrderStatusHistoryRepository
            orderStatusHistoryRepository;

    private final OrderAccessService orderAccessService;

    private final OrderMapper orderMapper;

    private final PaymentService paymentService;

    
    public OrderResponse getOrderById(UUID orderId) {

        Order order = findOrder(orderId);

        orderAccessService.validateReadAccess(order);

        List<OrderItem> items =
                orderItemRepository.findByOrder_Id(orderId);


        PaymentStatus paymentStatus =
                paymentService.getPaymentStatus(orderId);


        return orderMapper.toResponse(
                order,
                items,
                paymentStatus.name()
        );
    }

    public List<OrderStatusHistoryResponse> getOrderHistory(
            UUID orderId
    ) {

        Order order = findOrder(orderId);

        orderAccessService.validateReadAccess(order);

        return orderStatusHistoryRepository
                .findByOrder_IdOrderByCreatedAtAsc(orderId)
                .stream()
                .map(orderMapper::toHistoryResponse)
                .toList();
    }


    private Order findOrder(UUID orderId) {

        return orderRepository.findById(orderId)

                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        )
                );
    }
}
