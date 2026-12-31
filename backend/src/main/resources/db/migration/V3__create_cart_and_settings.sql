CREATE TABLE store_settings (
    id UUID PRIMARY KEY,
    min_order_cents INTEGER NOT NULL CHECK (min_order_cents >= 0)
);

INSERT INTO store_settings (id, min_order_cents)
VALUES ('44444444-4444-4444-4444-444444444444', 50000);

CREATE TABLE carts (
    id UUID PRIMARY KEY,
    user_id UUID,
    anonymous_token VARCHAR(80) UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT carts_owner_chk CHECK (user_id IS NOT NULL OR anonymous_token IS NOT NULL)
);

CREATE UNIQUE INDEX uq_carts_user_id ON carts (user_id) WHERE user_id IS NOT NULL;

CREATE TABLE cart_items (
    id UUID PRIMARY KEY,
    cart_id UUID NOT NULL REFERENCES carts (id) ON DELETE CASCADE,
    variant_id UUID NOT NULL REFERENCES product_variants (id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    UNIQUE (cart_id, variant_id)
);

CREATE INDEX idx_cart_items_cart ON cart_items (cart_id);
