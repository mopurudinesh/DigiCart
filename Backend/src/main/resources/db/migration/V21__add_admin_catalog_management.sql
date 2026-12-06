CREATE TABLE brands (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT NULL,
    logo_url VARCHAR(2048) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_brands_name UNIQUE (name),
    INDEX idx_brands_active_name (active, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO brands (name)
SELECT DISTINCT TRIM(brand)
FROM products
WHERE brand IS NOT NULL AND TRIM(brand) <> '';

ALTER TABLE categories
    ADD COLUMN image_url VARCHAR(2048) NULL AFTER description;

ALTER TABLE products
    ADD COLUMN sku VARCHAR(100) NULL AFTER name,
    ADD UNIQUE INDEX uk_products_sku (sku);
