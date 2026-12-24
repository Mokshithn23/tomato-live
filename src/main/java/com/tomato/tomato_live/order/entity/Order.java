
package com.tomato.tomato_live.order.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.tomato.tomato_live.customer.entity.Customer;
import com.tomato.tomato_live.order.enums.OrderStatus;
import com.tomato.tomato_live.restaurant.entity.Restaurant;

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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PLACED;


    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;


    @Column(
            name = "delivery_address",
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String deliveryAddress;


    @Column(name = "delivery_latitude", nullable = false)
    private double deliveryLatitude;


    @Column(name = "delivery_longitude", nullable = false)
    private double deliveryLongitude;


    @Column(name = "estimated_delivery_at")
    private Instant estimatedDeliveryAt;


    @Column(name = "accepted_at")
    private Instant acceptedAt;


    @Column(name = "ready_at")
    private Instant readyAt;


    @Column(name = "picked_up_at")
    private Instant pickedUpAt;


    @Column(name = "delivered_at")
    private Instant deliveredAt;


    @Column(name = "cancelled_at")
    private Instant cancelledAt;


    @Column(
            name = "cancellation_reason",
            columnDefinition = "TEXT"
    )
    private String cancellationReason;


    @Version
    @Column(nullable = false)
    private Long version;


    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private Instant createdAt;


    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;
    }


    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }
}
