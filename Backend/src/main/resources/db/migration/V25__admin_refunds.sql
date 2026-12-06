ALTER TABLE orders
    ADD COLUMN refund_status VARCHAR(24) NOT NULL DEFAULT 'NONE';

CREATE TABLE admin_refunds (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    requested_by BIGINT NOT NULL,
    idempotency_key VARCHAR(80) NOT NULL,
    provider_payment_id VARCHAR(100) NOT NULL,
    provider_refund_id VARCHAR(100) NULL,
    amount DECIMAL(19,2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    result_message VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_admin_refund_order (order_id),
    UNIQUE KEY uk_admin_refund_key (idempotency_key),
    UNIQUE KEY uk_admin_refund_provider (provider_refund_id),
    CONSTRAINT fk_admin_refund_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_admin_refund_actor FOREIGN KEY (requested_by) REFERENCES users(id),
    CONSTRAINT chk_admin_refund_amount CHECK (amount >= 1.00),
    CONSTRAINT chk_admin_refund_status CHECK (status IN ('REQUESTED','PENDING','PROCESSED','RECONCILIATION_REQUIRED'))
);
