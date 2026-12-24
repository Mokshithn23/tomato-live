
package com.tomato.tomato_live.payment.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.tomato.tomato_live.order.entity.Order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payment_events")
@Getter
@Setter
@NoArgsConstructor
public class PaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Column(
            name = "provider_event_id",
            nullable = false,
            unique = true,
            length = 255
    )
    private String providerEventId;


    @Column(
            name = "event_type",
            nullable = false,
            length = 100
    )
    private String eventType;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;


    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
            nullable = false,
            columnDefinition = "jsonb"
    )
    private String payload;


    @Column(
            name = "payload_hash",
            nullable = false,
            length = 64
    )
    private String payloadHash;


    @Column(
            name = "signature_timestamp",
            nullable = false
    )
    private Instant signatureTimestamp;


    @Column(
            name = "processed_at",
            nullable = false,
            updatable = false
    )
    private Instant processedAt;


    @PrePersist
    public void prePersist() {

        processedAt = Instant.now();
    }
}
