
package com.tomato.tomato_live.order.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.order.entity.IdempotencyKey;

@Repository
public interface IdempotencyKeyRepository
        extends JpaRepository<IdempotencyKey, UUID> {

    Optional<IdempotencyKey>
    findByCustomer_IdAndIdempotencyKey(
            UUID customerId,
            String idempotencyKey
    );

    boolean existsByCustomer_IdAndIdempotencyKey(
            UUID customerId,
            String idempotencyKey
    );
}
