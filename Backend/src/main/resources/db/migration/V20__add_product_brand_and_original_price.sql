ALTER TABLE products
    ADD COLUMN brand VARCHAR(100) NULL AFTER name,
    ADD COLUMN original_price DECIMAL(19,2) NULL AFTER price,
    ADD CONSTRAINT chk_products_original_price CHECK (original_price IS NULL OR original_price >= price),
    ADD INDEX idx_products_brand_active (brand, active);
