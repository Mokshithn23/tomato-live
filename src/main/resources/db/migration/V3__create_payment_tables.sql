CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL UNIQUE REFERENCES orders(id),

    provider VARCHAR(50) NOT NULL DEFAULT 'MOCK',

    amount NUMERIC(12,2) NOT NULL
        CHECK (amount >= 0),

    currency VARCHAR(3) NOT NULL DEFAULT 'INR',

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'SUCCEEDED',
            'FAILED',
            'REFUNDED'
        )),

    paid_at TIMESTAMPTZ,

    refunded_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE payment_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    provider_event_id VARCHAR(255) NOT NULL UNIQUE,

    event_type VARCHAR(100) NOT NULL,

    order_id UUID NOT NULL REFERENCES orders(id),

    payment_id UUID NOT NULL REFERENCES payments(id),

    payload JSONB NOT NULL,

    payload_hash VARCHAR(64) NOT NULL,

    signature_timestamp TIMESTAMPTZ NOT NULL,

    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


-- Indexes

CREATE INDEX idx_payments_status
    ON payments(status);

CREATE INDEX idx_payment_events_order
    ON payment_events(order_id);

CREATE INDEX idx_payment_events_payment
    ON payment_events(payment_id);

CREATE INDEX idx_payment_events_processed
    ON payment_events(processed_at);