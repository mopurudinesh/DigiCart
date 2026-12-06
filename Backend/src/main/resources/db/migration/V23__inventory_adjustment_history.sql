ALTER TABLE product_variants ADD COLUMN sku VARCHAR(100) NULL, ADD UNIQUE INDEX uk_product_variants_sku (sku);

CREATE TABLE inventory_adjustments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    variant_id BIGINT NULL,
    admin_user_id BIGINT NOT NULL,
    quantity_delta INT NOT NULL,
    previous_stock INT NOT NULL,
    resulting_stock INT NOT NULL,
    reason VARCHAR(240) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_inventory_adjustments_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT,
    CONSTRAINT fk_inventory_adjustments_variant FOREIGN KEY (variant_id) REFERENCES product_variants (id) ON DELETE RESTRICT,
    CONSTRAINT fk_inventory_adjustments_admin FOREIGN KEY (admin_user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT chk_inventory_adjustment_delta CHECK (quantity_delta <> 0),
    CONSTRAINT chk_inventory_adjustment_stocks CHECK (previous_stock >= 0 AND resulting_stock >= 0),
    INDEX idx_inventory_adjustment_created (created_at DESC, id DESC),
    INDEX idx_inventory_adjustment_product (product_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
