CREATE TABLE rider_offers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL REFERENCES orders(id),

    rider_id UUID NOT NULL REFERENCES riders(id),

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'ACCEPTED',
            'REJECTED',
            'EXPIRED',
            'CANCELLED'
        )),

    distance_km DOUBLE PRECISION NOT NULL
        CHECK (distance_km >= 0),

    attempt_number INTEGER NOT NULL DEFAULT 1
        CHECK (attempt_number > 0),

    offered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    expires_at TIMESTAMPTZ NOT NULL,

    responded_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_offer_expiration
        CHECK (expires_at > offered_at),

    CONSTRAINT uq_order_offer_attempt
        UNIQUE (order_id, attempt_number),

    CONSTRAINT uq_offer_identity
        UNIQUE (id, order_id, rider_id)
);


CREATE TABLE rider_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL REFERENCES orders(id),

    rider_id UUID NOT NULL REFERENCES riders(id),

    offer_id UUID NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL DEFAULT 'ASSIGNED'
        CHECK (status IN (
            'ASSIGNED',
            'PICKED_UP',
            'DELIVERED',
            'CANCELLED'
        )),

    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    picked_up_at TIMESTAMPTZ,

    delivered_at TIMESTAMPTZ,

    cancelled_at TIMESTAMPTZ,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_assignment_offer
        FOREIGN KEY (offer_id, order_id, rider_id)
        REFERENCES rider_offers(id, order_id, rider_id)
);


-- =====================================================
-- Concurrency protection
-- =====================================================

-- Only one pending offer per order

CREATE UNIQUE INDEX uq_pending_offer_per_order
    ON rider_offers(order_id)
    WHERE status = 'PENDING';


-- Only one accepted offer per order

CREATE UNIQUE INDEX uq_accepted_offer_per_order
    ON rider_offers(order_id)
    WHERE status = 'ACCEPTED';


-- Only one active assignment per order

CREATE UNIQUE INDEX uq_active_assignment_per_order
    ON rider_assignments(order_id)
    WHERE status IN ('ASSIGNED', 'PICKED_UP');


-- =====================================================
-- Performance indexes
-- =====================================================

CREATE INDEX idx_rider_offers_rider_status
    ON rider_offers(rider_id, status);

CREATE INDEX idx_rider_offers_expiration
    ON rider_offers(expires_at)
    WHERE status = 'PENDING';

CREATE INDEX idx_rider_assignments_rider_status
    ON rider_assignments(rider_id, status);

CREATE INDEX idx_rider_assignments_order
    ON rider_assignments(order_id);