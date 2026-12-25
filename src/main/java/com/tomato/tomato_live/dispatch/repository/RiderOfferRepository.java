
package com.tomato.tomato_live.dispatch.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tomato.tomato_live.dispatch.entity.RiderOffer;
import com.tomato.tomato_live.dispatch.enums.RiderOfferStatus;

import jakarta.persistence.LockModeType;

public interface RiderOfferRepository
        extends JpaRepository<RiderOffer, UUID> {


    // 1. Find an offer belonging to a particular rider

    Optional<RiderOffer> findByIdAndRider_Id(
            UUID offerId,
            UUID riderId
    );


    // 2. Find valid pending offers for a rider

    List<RiderOffer>
    findByRider_IdAndStatusAndExpiresAtAfterOrderByOfferedAtAsc(
            UUID riderId,
            RiderOfferStatus status,
            Instant now
    );


    // 3. Find an offer for an order by status

    Optional<RiderOffer> findByOrder_IdAndStatus(
            UUID orderId,
            RiderOfferStatus status
    );


    // 4. Check whether an order has an offer with a status

    boolean existsByOrder_IdAndStatus(
            UUID orderId,
            RiderOfferStatus status
    );


    // 5. Count reserved capacity

    long countByRider_IdAndStatusAndExpiresAtAfter(
            UUID riderId,
            RiderOfferStatus status,
            Instant now
    );


    // 6. Find all previous dispatch attempts

    List<RiderOffer> findByOrder_IdOrderByAttemptNumberAsc(
            UUID orderId
    );


    // 7. Find the latest dispatch attempt

    Optional<RiderOffer>
    findFirstByOrder_IdOrderByAttemptNumberDesc(
            UUID orderId
    );


    // 8. Find previously attempted riders

    @Query("""
            SELECT DISTINCT o.rider.id
            FROM RiderOffer o
            WHERE o.order.id = :orderId
            """)
    List<UUID> findAttemptedRiderIds(
            @Param("orderId") UUID orderId
    );


    // 9. Find expired pending offer IDs in bounded batches

    @Query("""
            SELECT o.id
            FROM RiderOffer o
            WHERE o.status = :status
            AND o.expiresAt <= :now
            ORDER BY o.expiresAt ASC, o.id ASC
            """)
    List<UUID> findExpiredOfferIds(
            @Param("status") RiderOfferStatus status,
            @Param("now") Instant now,
            Pageable pageable
    );


    // 10. Lock an offer before modifying it

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT o
            FROM RiderOffer o
            WHERE o.id = :offerId
            """)
    Optional<RiderOffer> findByIdForUpdate(
            @Param("offerId") UUID offerId
    );


    // 11. Find order ID without locking the offer first

    @Query("""
            SELECT o.order.id
            FROM RiderOffer o
            WHERE o.id = :offerId
            """)
    Optional<UUID> findOrderIdByOfferId(
            @Param("offerId") UUID offerId
    );
}
