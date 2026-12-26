
package com.tomato.tomato_live.dispatch.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tomato.tomato_live.dispatch.entity.RiderAssignment;
import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;

import jakarta.persistence.LockModeType;

public interface RiderAssignmentRepository
        extends JpaRepository<RiderAssignment, UUID> {


    // 1. Find assignment created from an accepted offer

    Optional<RiderAssignment> findByOffer_Id(
            UUID offerId
    );


    // 2. Check whether an offer already created an assignment

    boolean existsByOffer_Id(
            UUID offerId
    );


    // 3. Find an order's active assignment

    Optional<RiderAssignment> findByOrder_IdAndStatusIn(
            UUID orderId,
            Collection<RiderAssignmentStatus> statuses
    );


    // 4. Check whether an order is already assigned

    boolean existsByOrder_IdAndStatusIn(
            UUID orderId,
            Collection<RiderAssignmentStatus> statuses
    );


    // 5. Count a rider's active assignments

    long countByRider_IdAndStatusIn(
            UUID riderId,
            Collection<RiderAssignmentStatus> statuses
    );


    // 6. Retrieve a rider's active assignments

    List<RiderAssignment>
    findByRider_IdAndStatusInOrderByAssignedAtAsc(
            UUID riderId,
            Collection<RiderAssignmentStatus> statuses
    );


    // 7. Verify rider assignment ownership

    boolean existsByOrder_IdAndRider_IdAndStatusIn(
            UUID orderId,
            UUID riderId,
            Collection<RiderAssignmentStatus> statuses
    );


    // 8. Retrieve order assignment history

    List<RiderAssignment> findByOrder_IdOrderByAssignedAtAsc(
            UUID orderId
    );


    // 9. Lock assignment by ID

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM RiderAssignment a
            WHERE a.id = :assignmentId
            """)
    Optional<RiderAssignment> findByIdForUpdate(
            @Param("assignmentId") UUID assignmentId
    );


    // 10. Lock an order's active assignment

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM RiderAssignment a
            WHERE a.order.id = :orderId
            AND a.status IN :statuses
            """)
    Optional<RiderAssignment> findActiveAssignmentForUpdate(
            @Param("orderId") UUID orderId,
            @Param("statuses")
            Collection<RiderAssignmentStatus> statuses
    );

    long countByStatusIn(
        Collection<RiderAssignmentStatus> statuses
    );
}
