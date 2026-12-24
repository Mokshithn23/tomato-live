
package com.tomato.tomato_live.payment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.payment.entity.PaymentEvent;

@Repository
public interface PaymentEventRepository
        extends JpaRepository<PaymentEvent, UUID> {


    Optional<PaymentEvent> findByProviderEventId(
            String providerEventId
    );


    boolean existsByProviderEventId(
            String providerEventId
    );


    List<PaymentEvent> findByOrder_IdOrderByProcessedAtAsc(
            UUID orderId
    );


    long countByOrder_Id(UUID orderId);
}
