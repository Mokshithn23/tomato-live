
package com.tomato.tomato_live.dispatch.entity;

import java.time.Instant;
import java.util.UUID;

import com.tomato.tomato_live.dispatch.enums.RiderAssignmentStatus;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rider_assignments")
@Getter
@Setter
@NoArgsConstructor
public class RiderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rider_id", nullable = false)
    private Rider rider;


    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "offer_id",
            nullable = false,
            unique = true
    )
    private RiderOffer offer;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiderAssignmentStatus status =
            RiderAssignmentStatus.ASSIGNED;


    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;


    @Column(name = "picked_up_at")
    private Instant pickedUpAt;


    @Column(name = "delivered_at")
    private Instant deliveredAt;


    @Column(name = "cancelled_at")
    private Instant cancelledAt;


    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        if (assignedAt == null) {

            assignedAt = now;
        }

        updatedAt = now;
    }


    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }
}
