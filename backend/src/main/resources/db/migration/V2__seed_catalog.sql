INSERT INTO categories (id, name, slug, active) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Vestidos', 'vestidos', TRUE),
    ('22222222-2222-2222-2222-222222222222', 'Blusas', 'blusas', TRUE),
    ('33333333-3333-3333-3333-333333333333', 'Calças', 'calcas', TRUE);

INSERT INTO products (id, category_id, name, slug, code, description, wholesale_price, active) VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '11111111-1111-1111-1111-111111111111', 'Vestido midi floral', 'vestido-midi-floral', 'PK-1001', 'Vestido midi em viscose, ideal para revenda no atacado.', 39.90, TRUE),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', '22222222-2222-2222-2222-222222222222', 'Blusa canelada manga curta', 'blusa-canelada-manga-curta', 'PK-1002', 'Blusa canelada com caimento leve para o dia a dia.', 29.90, TRUE),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', '33333333-3333-3333-3333-333333333333', 'Calça wide leg jeans', 'calca-wide-leg-jeans', 'PK-1003', 'Calça wide leg em jeans com cintura alta.', 69.90, TRUE),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa4', '22222222-2222-2222-2222-222222222222', 'Regata básica', 'regata-basica', 'PK-1004', 'Regata básica de malha para revenda.', 19.90, TRUE),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa5', '11111111-1111-1111-1111-111111111111', 'Vestido curto inativo', 'vestido-curto-inativo', 'PK-1005', 'Produto inativo que não deve aparecer no catálogo.', 49.90, FALSE);

INSERT INTO product_images (id, product_id, url, sort_order) VALUES
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '/uploads/pk-1001.svg', 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '/uploads/pk-1001-b.svg', 2),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb3', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', '/uploads/pk-1002.svg', 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb4', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', '/uploads/pk-1003.svg', 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb5', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa4', '/uploads/pk-1004.svg', 1);

INSERT INTO product_variants (id, product_id, sku, color, size, stock) VALUES
    ('cccccccc-cccc-cccc-cccc-cccccccccc01', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'PK-1001-AZ-M', 'Azul', 'M', 8),
    ('cccccccc-cccc-cccc-cccc-cccccccccc02', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'PK-1001-AZ-G', 'Azul', 'G', 3),
    ('cccccccc-cccc-cccc-cccc-cccccccccc03', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'PK-1001-RS-M', 'Rosa', 'M', 0),
    ('cccccccc-cccc-cccc-cccc-cccccccccc04', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'PK-1002-BR-P', 'Branco', 'P', 12),
    ('cccccccc-cccc-cccc-cccc-cccccccccc05', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'PK-1002-BR-M', 'Branco', 'M', 6),
    ('cccccccc-cccc-cccc-cccc-cccccccccc06', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'PK-1002-PT-M', 'Preto', 'M', 4),
    ('cccccccc-cccc-cccc-cccc-cccccccccc07', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', 'PK-1003-AZ-38', 'Azul', '38', 5),
    ('cccccccc-cccc-cccc-cccc-cccccccccc08', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', 'PK-1003-AZ-40', 'Azul', '40', 2),
    ('cccccccc-cccc-cccc-cccc-cccccccccc09', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa4', 'PK-1004-PT-U', 'Preto', 'U', 0),
    ('cccccccc-cccc-cccc-cccc-cccccccccc10', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa5', 'PK-1005-VD-M', 'Verde', 'M', 7);
