DELETE FROM cart_items
WHERE cart_id IN (
    SELECT id FROM carts WHERE user_id IS NOT NULL
);

DELETE FROM carts WHERE user_id IS NOT NULL;

CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,
    whatsapp VARCHAR(20) NOT NULL,
    document_type VARCHAR(4) NOT NULL CHECK (document_type IN ('CPF', 'CNPJ')),
    document VARCHAR(14) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

ALTER TABLE carts
    ADD CONSTRAINT fk_carts_user FOREIGN KEY (user_id) REFERENCES users (id);
