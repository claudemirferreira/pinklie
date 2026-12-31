ALTER TABLE store_settings
    ADD COLUMN whatsapp_number VARCHAR(20) NOT NULL DEFAULT '5592999999999';

ALTER TABLE orders
    ALTER COLUMN user_id DROP NOT NULL,
    ALTER COLUMN cep DROP NOT NULL,
    ALTER COLUMN street DROP NOT NULL,
    ALTER COLUMN number DROP NOT NULL,
    ALTER COLUMN neighborhood DROP NOT NULL,
    ALTER COLUMN city DROP NOT NULL,
    ALTER COLUMN state DROP NOT NULL,
    ADD COLUMN customer_name VARCHAR(180),
    ADD COLUMN customer_whatsapp VARCHAR(20),
    ADD COLUMN payment_method VARCHAR(16),
    ADD COLUMN awaiting_payment_at TIMESTAMPTZ;

UPDATE orders
SET awaiting_payment_at = created_at
WHERE status = 'AWAITING_PAYMENT' AND awaiting_payment_at IS NULL;

INSERT INTO users (id, name, email, password_hash, whatsapp, document_type, document, role, active)
VALUES (
    '55555555-5555-5555-5555-555555555555',
    'Equipe Pinklie',
    'nina.v@example.com',
    '$2a$10$JP8P45.dfaOJAzlRclmNk.W0To1Uyyu4CHC/A.8x35msBDLsOCN8a',
    '92999999999',
    'CPF',
    '39053344705',
    'ADMIN',
    TRUE
);
