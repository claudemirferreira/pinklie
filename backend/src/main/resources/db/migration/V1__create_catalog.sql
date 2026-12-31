CREATE TABLE categories (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(140) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE products (
    id UUID PRIMARY KEY,
    category_id UUID NOT NULL REFERENCES categories (id),
    name VARCHAR(180) NOT NULL,
    slug VARCHAR(200) NOT NULL UNIQUE,
    code VARCHAR(60) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    wholesale_price NUMERIC(12, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE product_images (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products (id),
    url VARCHAR(400) NOT NULL,
    sort_order INTEGER NOT NULL
);

CREATE TABLE product_variants (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES products (id),
    sku VARCHAR(80) NOT NULL UNIQUE,
    color VARCHAR(60) NOT NULL,
    size VARCHAR(20) NOT NULL,
    stock INTEGER NOT NULL CHECK (stock >= 0),
    UNIQUE (product_id, color, size)
);

CREATE INDEX idx_products_active ON products (active);
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_variants_product ON product_variants (product_id);
CREATE INDEX idx_variants_color_size ON product_variants (color, size);
