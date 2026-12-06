CREATE TABLE product_variants (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    variant_key CHAR(64) NOT NULL,
    display_label VARCHAR(255) NOT NULL,
    option_values TEXT NOT NULL,
    description TEXT NULL,
    price DECIMAL(19,2) NULL,
    stock INT NOT NULL,
    image_url VARCHAR(2048) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    version BIGINT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_product_variants_product FOREIGN KEY (product_id) REFERENCES products (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT uk_variant_product_key UNIQUE (product_id, variant_key),
    CONSTRAINT chk_product_variant_stock CHECK (stock >= 0),
    CONSTRAINT chk_product_variant_price CHECK (price IS NULL OR price > 0),
    INDEX idx_product_variants_product_active (product_id, active, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE cart_items
    ADD COLUMN variant_id BIGINT NULL AFTER product_id,
    DROP INDEX uk_cart_items_user_product,
    ADD COLUMN variant_key BIGINT GENERATED ALWAYS AS (COALESCE(variant_id, 0)) STORED,
    ADD CONSTRAINT fk_cart_items_variant FOREIGN KEY (variant_id) REFERENCES product_variants (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    ADD UNIQUE INDEX uk_cart_items_user_product_variant (user_id, product_id, variant_key);

ALTER TABLE order_items
    ADD COLUMN variant_id BIGINT NULL AFTER product_id,
    ADD COLUMN variant_label VARCHAR(255) NULL AFTER product_name,
    ADD COLUMN variant_options TEXT NULL AFTER variant_label,
    ADD CONSTRAINT fk_order_items_variant FOREIGN KEY (variant_id) REFERENCES product_variants (id)
        ON DELETE SET NULL ON UPDATE RESTRICT,
    ADD INDEX idx_order_items_variant (variant_id);
