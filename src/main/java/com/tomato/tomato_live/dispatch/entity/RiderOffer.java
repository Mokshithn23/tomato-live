
package com.tomato.tomato_live.dispatch.entity;

import java.time.Instant;
import java.util.UUID;

import com.tomato.tomato_live.dispatch.enums.RiderOfferStatus;
import com.tomato.tomato_live.order.entity.Order;
import com.tomato.tomato_live.rider.entity.Rider;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "rider_offers")
@Getter
@Setter
@NoArgsConstructor
public class RiderOffer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rider_id", nullable = false)
    private Rider rider;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiderOfferStatus status =
            RiderOfferStatus.PENDING;


    @Column(name = "distance_km", nullable = false)
    private double distanceKm;


    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber = 1;


    @Column(name = "offered_at", nullable = false)
    private Instant offeredAt;


    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;


    @Column(name = "responded_at")
    private Instant respondedAt;


    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;


    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        if (createdAt == null) {

            createdAt = now;
        }

        if (offeredAt == null) {

            offeredAt = now;
        }
    }
}
