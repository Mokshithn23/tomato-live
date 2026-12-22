CREATE TABLE orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    customer_id UUID NOT NULL REFERENCES customers(id),
    restaurant_id UUID NOT NULL REFERENCES restaurants(id),

    status VARCHAR(20) NOT NULL DEFAULT 'PLACED'
        CHECK (status IN (
            'PLACED',
            'ACCEPTED',
            'READY',
            'PICKED_UP',
            'DELIVERED',
            'CANCELLED'
        )),

    total NUMERIC(12,2) NOT NULL
        CHECK (total >= 0),

    delivery_address TEXT NOT NULL,

    delivery_latitude DOUBLE PRECISION NOT NULL
        CHECK (delivery_latitude BETWEEN -90 AND 90),

    delivery_longitude DOUBLE PRECISION NOT NULL
        CHECK (delivery_longitude BETWEEN -180 AND 180),

    estimated_delivery_at TIMESTAMPTZ,

    accepted_at TIMESTAMPTZ,
    ready_at TIMESTAMPTZ,
    picked_up_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,

    cancellation_reason TEXT,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE TABLE order_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL REFERENCES orders(id),

    item_name VARCHAR(150) NOT NULL,

    quantity INTEGER NOT NULL
        CHECK (quantity > 0),

    unit_price NUMERIC(12,2) NOT NULL
        CHECK (unit_price >= 0),

    subtotal NUMERIC(12,2)
        GENERATED ALWAYS AS (quantity * unit_price) STORED
);


CREATE TABLE idempotency_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    customer_id UUID NOT NULL REFERENCES customers(id),

    idempotency_key VARCHAR(255) NOT NULL,

    request_hash VARCHAR(64) NOT NULL,

    order_id UUID NOT NULL UNIQUE REFERENCES orders(id),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_customer_idempotency_key
        UNIQUE (customer_id, idempotency_key)
);


CREATE TABLE order_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL REFERENCES orders(id),

    previous_status VARCHAR(20)
        CHECK (previous_status IN (
            'PLACED', 'ACCEPTED', 'READY',
            'PICKED_UP', 'DELIVERED', 'CANCELLED'
        )),

    new_status VARCHAR(20) NOT NULL
        CHECK (new_status IN (
            'PLACED', 'ACCEPTED', 'READY',
            'PICKED_UP', 'DELIVERED', 'CANCELLED'
        )),

    changed_by UUID REFERENCES users(id),

    reason TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


CREATE INDEX idx_orders_customer_created
    ON orders(customer_id, created_at DESC);

CREATE INDEX idx_orders_restaurant_status
    ON orders(restaurant_id, status);

CREATE INDEX idx_orders_status_created
    ON orders(status, created_at);

CREATE INDEX idx_order_items_order
    ON order_items(order_id);

CREATE INDEX idx_order_status_history_order
    ON order_status_history(order_id, created_at);