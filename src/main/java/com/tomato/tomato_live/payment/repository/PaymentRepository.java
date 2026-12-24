
package com.tomato.tomato_live.payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.payment.entity.Payment;

import jakarta.persistence.LockModeType;

@Repository
public interface PaymentRepository
        extends JpaRepository<Payment, UUID> {


    Optional<Payment> findByOrder_Id(UUID orderId);


    boolean existsByOrder_Id(UUID orderId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM Payment p
            WHERE p.order.id = :orderId
            """)
    Optional<Payment> findByOrderIdForUpdate(
            @Param("orderId") UUID orderId
    );
}
