ALTER TABLE store_settings
    ADD COLUMN manaus_shipping_cents INTEGER NOT NULL DEFAULT 2500,
    ADD COLUMN manaus_deadline_days INTEGER NOT NULL DEFAULT 2;

CREATE TABLE addresses (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users (id),
    cep VARCHAR(9) NOT NULL,
    street VARCHAR(180) NOT NULL,
    number VARCHAR(20) NOT NULL,
    neighborhood VARCHAR(120) NOT NULL,
    city VARCHAR(80) NOT NULL,
    state VARCHAR(2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_addresses_user ON addresses (user_id);

CREATE SEQUENCE order_number_seq START 1;

CREATE TABLE orders (
    id UUID PRIMARY KEY,
    order_number VARCHAR(32) NOT NULL UNIQUE,
    user_id UUID NOT NULL REFERENCES users (id),
    status VARCHAR(32) NOT NULL,
    channel VARCHAR(16) NOT NULL,
    subtotal_cents INTEGER NOT NULL,
    shipping_cents INTEGER NOT NULL,
    total_cents INTEGER NOT NULL,
    deadline_days INTEGER NOT NULL,
    cep VARCHAR(9) NOT NULL,
    street VARCHAR(180) NOT NULL,
    number VARCHAR(20) NOT NULL,
    neighborhood VARCHAR(120) NOT NULL,
    city VARCHAR(80) NOT NULL,
    state VARCHAR(2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orders_user ON orders (user_id);

CREATE TABLE order_items (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders (id),
    variant_id UUID NOT NULL REFERENCES product_variants (id),
    product_name VARCHAR(180) NOT NULL,
    color VARCHAR(60) NOT NULL,
    size VARCHAR(20) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12, 2) NOT NULL
);

CREATE INDEX idx_order_items_order ON order_items (order_id);
