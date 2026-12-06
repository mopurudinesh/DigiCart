CREATE TABLE product_image_search_index (
    product_image_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    perceptual_hash CHAR(16) NULL,
    status VARCHAR(16) NOT NULL,
    attempted_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (product_image_id),
    CONSTRAINT fk_product_image_search_image
        FOREIGN KEY (product_image_id) REFERENCES product_images (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT fk_product_image_search_product
        FOREIGN KEY (product_id) REFERENCES products (id)
        ON DELETE CASCADE ON UPDATE RESTRICT,
    CONSTRAINT chk_product_image_search_status
        CHECK (status IN ('INDEXED', 'FAILED')),
    INDEX idx_product_image_search_product (product_id),
    INDEX idx_product_image_search_status_attempted (status, attempted_at)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
