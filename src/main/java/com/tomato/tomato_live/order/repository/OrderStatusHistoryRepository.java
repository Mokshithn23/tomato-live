
package com.tomato.tomato_live.order.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.order.entity.OrderStatusHistory;
import com.tomato.tomato_live.order.enums.OrderStatus;

@Repository
public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, UUID> {

    List<OrderStatusHistory>
    findByOrder_IdOrderByCreatedAtAsc(
            UUID orderId
    );

    Optional<OrderStatusHistory>
    findFirstByOrder_IdOrderByCreatedAtDesc(
            UUID orderId
    );

    Optional<OrderStatusHistory>
    findFirstByOrder_IdAndNewStatusOrderByCreatedAtDesc(
            UUID orderId,
            OrderStatus newStatus
    );

    long countByOrder_Id(UUID orderId);
}
