CREATE TABLE coupons (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(40) NOT NULL,
    discount_type VARCHAR(12) NOT NULL,
    discount_value DECIMAL(12,2) NOT NULL,
    min_subtotal DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    max_discount DECIMAL(19,2) NULL,
    starts_at DATETIME NULL,
    ends_at DATETIME NULL,
    usage_limit INT NULL,
    per_customer_limit INT NOT NULL DEFAULT 1,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_coupons_code (code),
    CONSTRAINT fk_coupons_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_coupons_type CHECK (discount_type IN ('PERCENT','FIXED')),
    CONSTRAINT chk_coupons_value CHECK (discount_value > 0),
    CONSTRAINT chk_coupons_limits CHECK ((usage_limit IS NULL OR usage_limit > 0) AND per_customer_limit > 0),
    INDEX idx_coupons_active_window (active, starts_at, ends_at)
);

CREATE TABLE coupon_redemptions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    coupon_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    discount_amount DECIMAL(19,2) NOT NULL,
    status VARCHAR(12) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_coupon_redemption_order (order_id),
    INDEX idx_coupon_redemption_usage (coupon_id, status),
    INDEX idx_coupon_redemption_customer (coupon_id, user_id, status),
    CONSTRAINT fk_coupon_redemption_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id),
    CONSTRAINT fk_coupon_redemption_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_coupon_redemption_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_coupon_redemption_status CHECK (status IN ('RESERVED','REDEEMED','RELEASED'))
);

ALTER TABLE orders
    ADD COLUMN coupon_id BIGINT NULL,
    ADD COLUMN coupon_code VARCHAR(40) NULL,
    ADD COLUMN discount_amount DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    ADD CONSTRAINT fk_orders_coupon FOREIGN KEY (coupon_id) REFERENCES coupons(id);
