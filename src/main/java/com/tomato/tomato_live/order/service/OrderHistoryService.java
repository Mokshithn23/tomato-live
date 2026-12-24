
package com.tomato.tomato_live.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.tomato.tomato_live.auth.entity.User;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.entity.OrderStatusHistory;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.order.repository.OrderStatusHistoryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderHistoryService {

    private final OrderStatusHistoryRepository
            orderStatusHistoryRepository;


    @Transactional(propagation = Propagation.MANDATORY)
    public void recordStatusChange(
            Order order,
            OrderStatus previousStatus,
            OrderStatus newStatus,
            User changedBy,
            String reason
    ) {

        OrderStatusHistory history =
                new OrderStatusHistory();

        history.setOrder(order);

        history.setPreviousStatus(previousStatus);

        history.setNewStatus(newStatus);

        history.setChangedBy(changedBy);

        history.setReason(reason);

        orderStatusHistoryRepository.save(history);
    }
}
