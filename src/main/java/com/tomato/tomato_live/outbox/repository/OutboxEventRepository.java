
package com.tomato.tomato_live.outbox.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.outbox.entity.OutboxEvent;

import jakarta.persistence.LockModeType;

@Repository
public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, UUID> {


    @Query(value = """
            SELECT *
            FROM outbox_events
            WHERE status = 'PENDING'
              AND next_attempt_at <= :now
            ORDER BY next_attempt_at, created_at
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> findPendingEventsForUpdate(

            @Param("now") Instant now,

            @Param("batchSize") int batchSize
    );


    @Query(value = """
            SELECT *
            FROM outbox_events
            WHERE status = 'PROCESSING'
              AND locked_at <= :cutoff
            ORDER BY locked_at
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> findStaleEventsForUpdate(

            @Param("cutoff") Instant cutoff,

            @Param("batchSize") int batchSize
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM OutboxEvent e
            WHERE e.id = :id
            """)
    Optional<OutboxEvent> findByIdForUpdate(
            @Param("id") UUID id
    );
}
