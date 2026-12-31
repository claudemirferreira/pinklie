ALTER TABLE store_settings
    ADD COLUMN pix_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN card_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN boleto_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN pix_expires_minutes INTEGER NOT NULL DEFAULT 30,
    ADD COLUMN boleto_due_days INTEGER NOT NULL DEFAULT 3;

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders (id),
    method VARCHAR(16) NOT NULL CHECK (method IN ('PIX', 'CARD', 'BOLETO')),
    status VARCHAR(16) NOT NULL,
    external_id VARCHAR(80) NOT NULL UNIQUE,
    qr_code TEXT,
    qr_code_base64 TEXT,
    digitable_line VARCHAR(80),
    expires_at TIMESTAMPTZ,
    payload TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_order ON payments (order_id);
CREATE INDEX idx_payments_status_expires ON payments (status, expires_at);
