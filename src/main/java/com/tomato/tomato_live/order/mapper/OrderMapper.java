
package com.tomato.tomato_live.order.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import com.tomato.tomato_live.order.dto.OrderItemResponse;
import com.tomato.tomato_live.order.dto.OrderResponse;
import com.tomato.tomato_live.order.dto.OrderStatusHistoryResponse;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderItem;
import com.tomato.tomato_live.order.entity.OrderStatusHistory;

@Component
public class OrderMapper {

    public OrderItemResponse toItemResponse(
            OrderItem item
    ) {

        BigDecimal subtotal = item.getSubtotal();

        if (subtotal == null) {

            subtotal = item.getUnitPrice()
                    .multiply(
                            BigDecimal.valueOf(item.getQuantity())
                    );
        }

        return new OrderItemResponse(
                item.getId(),
                item.getItemName(),
                item.getQuantity(),
                item.getUnitPrice(),
                subtotal
        );
    }


    public OrderResponse toResponse(
            Order order,
            List<OrderItem> items,
            String paymentStatus
    ) {

        List<OrderItemResponse> itemResponses =
                items.stream()
                        .map(this::toItemResponse)
                        .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomer().getId(),
                order.getRestaurant().getId(),
                order.getRestaurant().getName(),
                order.getStatus(),
                order.getTotal(),
                paymentStatus,
                order.getDeliveryAddress(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                itemResponses,
                order.getEstimatedDeliveryAt(),
                order.getAcceptedAt(),
                order.getReadyAt(),
                order.getPickedUpAt(),
                order.getDeliveredAt(),
                order.getCancelledAt(),
                order.getCancellationReason(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }


    public OrderStatusHistoryResponse toHistoryResponse(
            OrderStatusHistory history
    ) {

        return new OrderStatusHistoryResponse(
                history.getId(),
                history.getPreviousStatus(),
                history.getNewStatus(),

                history.getChangedBy() == null
                        ? null
                        : history.getChangedBy().getId(),

                history.getReason(),
                history.getCreatedAt()
        );
    }
}
