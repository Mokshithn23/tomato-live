
package com.tomato.tomato_live.outbox.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.tomato.tomato_live.outbox.enums.OutboxStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@NoArgsConstructor
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Column(
            name = "aggregate_type",
            nullable = false,
            length = 50
    )
    private String aggregateType;


    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;


    @Column(
            name = "event_type",
            nullable = false,
            length = 100
    )
    private String eventType;


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OutboxStatus status = OutboxStatus.PENDING;


    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;


    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;


    @Column(name = "locked_at")
    private Instant lockedAt;


    @Column(name = "lock_token")
    private UUID lockToken;


    @Column(name = "published_at")
    private Instant publishedAt;


    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;


    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;


    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    @PrePersist
    public void prePersist() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;

        if (nextAttemptAt == null) {
            nextAttemptAt = now;
        }
    }


    @PreUpdate
    public void preUpdate() {

        updatedAt = Instant.now();
    }
}
