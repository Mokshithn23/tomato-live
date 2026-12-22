CREATE TABLE outbox_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    aggregate_type VARCHAR(50) NOT NULL,

    aggregate_id UUID NOT NULL,

    event_type VARCHAR(100) NOT NULL,

    payload JSONB NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'PUBLISHED',
            'FAILED'
        )),

    retry_count INTEGER NOT NULL DEFAULT 0
        CHECK (retry_count >= 0),

    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    locked_at TIMESTAMPTZ,

    lock_token UUID,

    published_at TIMESTAMPTZ,

    last_error TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_outbox_published
        CHECK (
            status <> 'PUBLISHED'
            OR published_at IS NOT NULL
        ),

    CONSTRAINT chk_outbox_processing_lock
        CHECK (
            status <> 'PROCESSING'
            OR (
                locked_at IS NOT NULL
                AND lock_token IS NOT NULL
            )
        )
);


-- Find events ready for publishing or retry

CREATE INDEX idx_outbox_pending
    ON outbox_events(next_attempt_at, created_at)
    WHERE status = 'PENDING';


-- Recover events abandoned by crashed publishers

CREATE INDEX idx_outbox_processing
    ON outbox_events(locked_at)
    WHERE status = 'PROCESSING';


-- Find events belonging to a particular entity

CREATE INDEX idx_outbox_aggregate
    ON outbox_events(aggregate_type, aggregate_id);


-- Support cleanup of old published events

CREATE INDEX idx_outbox_published
    ON outbox_events(published_at)
    WHERE status = 'PUBLISHED';