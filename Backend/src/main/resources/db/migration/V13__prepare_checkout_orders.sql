ALTER TABLE orders
    DROP CHECK chk_orders_amounts,
    ADD COLUMN platform_fee DECIMAL(19, 2) NOT NULL DEFAULT 0.00 AFTER shipping_amount,
    ADD COLUMN gst_amount DECIMAL(19, 2) NOT NULL DEFAULT 0.00 AFTER platform_fee,
    ADD COLUMN inventory_reservation_active BOOLEAN NOT NULL DEFAULT FALSE AFTER paid_at,
    ADD COLUMN expires_at DATETIME(6) NULL AFTER inventory_reservation_active,
    ADD INDEX idx_orders_status_expires (status, expires_at),
    ADD CONSTRAINT chk_orders_amounts CHECK (
        subtotal_amount >= 0
        AND shipping_amount >= 0
        AND platform_fee >= 0
        AND gst_amount >= 0
        AND total_amount = subtotal_amount + shipping_amount + platform_fee + gst_amount
    );

ALTER TABLE payment_attempts
    ADD COLUMN reconciled_at DATETIME(6) NULL AFTER updated_at;
