
package com.tomato.tomato_live.order.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.order.entity.OrderItem;

@Repository
public interface OrderItemRepository
        extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrder_Id(UUID orderId);

    long countByOrder_Id(UUID orderId);
}
