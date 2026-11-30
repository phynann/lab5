-- Product test data
-- Three rows to test derived query countByPriceCentsLessThan(2000) == 2
INSERT INTO product (id, name, price_cents, sku, price, stock) VALUES
    (1, 'Mechanical Keyboard', 4990, 'KB-01', 49.90, 5),
    (2, 'Wireless Mouse', 7990, 'MW-01', 79.90, 3),
    (3, 'USB Hub', 999, 'UH-01', 9.99, 10);
