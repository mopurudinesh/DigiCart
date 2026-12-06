CREATE TABLE orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    subtotal_amount DECIMAL(19, 2) NOT NULL,
    shipping_amount DECIMAL(19, 2) NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    razorpay_order_id VARCHAR(100) NULL,
    razorpay_payment_id VARCHAR(100) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    paid_at DATETIME(6) NULL,
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT uk_orders_razorpay_order_id UNIQUE (razorpay_order_id),
    CONSTRAINT uk_orders_razorpay_payment_id UNIQUE (razorpay_payment_id),
    CONSTRAINT chk_orders_status CHECK (
        status IN ('PENDING', 'SUCCESS', 'FAILED', 'CANCELLED', 'EXPIRED')
    ),
    CONSTRAINT chk_orders_amounts CHECK (
        subtotal_amount >= 0
        AND shipping_amount >= 0
        AND total_amount = subtotal_amount + shipping_amount
    ),
    CONSTRAINT chk_orders_currency CHECK (currency = 'INR'),
    INDEX idx_orders_user_status_created (user_id, status, created_at),
    INDEX idx_orders_status_paid_at (status, paid_at)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE order_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NULL,
    product_name VARCHAR(200) NOT NULL,
    product_description TEXT NOT NULL,
    product_image_url VARCHAR(2048) NULL,
    category_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    line_total DECIMAL(19, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products (id)
        ON DELETE SET NULL ON UPDATE RESTRICT,
    CONSTRAINT chk_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT chk_order_items_amounts CHECK (
        unit_price > 0 AND line_total = unit_price * quantity
    ),
    INDEX idx_order_items_order_id (order_id),
    INDEX idx_order_items_category_name (category_name)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
