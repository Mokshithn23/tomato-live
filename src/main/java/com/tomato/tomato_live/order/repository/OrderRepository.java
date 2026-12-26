
package com.tomato.tomato_live.order.repository;

import java.util.Optional;
import java.util.UUID;
import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.order.enums.OrderStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface OrderRepository
        extends JpaRepository<Order, UUID> {

    Optional<Order> findByIdAndCustomer_Id(
            UUID orderId,
            UUID customerId
    );

    Optional<Order> findByIdAndRestaurant_Id(
            UUID orderId,
            UUID restaurantId
    );

    Page<Order> findByCustomer_IdOrderByCreatedAtDesc(
            UUID customerId,
            Pageable pageable
    );

    Page<Order> findByRestaurant_IdAndStatus(
            UUID restaurantId,
            OrderStatus status,
            Pageable pageable
    );

    Page<Order> findByStatus(
            OrderStatus status,
            Pageable pageable
    );

    long countByStatus(OrderStatus status);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT o
            FROM Order o
            WHERE o.id = :orderId
            """)
    Optional<Order> findByIdForUpdate(
            @Param("orderId") UUID orderId
    );

    long countByStatusIn(Collection<OrderStatus> statuses);


    boolean existsByRestaurant_IdAndStatusIn(
            UUID restaurantId,
            Collection<OrderStatus> statuses
    );
}
