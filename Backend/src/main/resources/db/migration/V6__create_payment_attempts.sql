CREATE TABLE payment_attempts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    provider VARCHAR(24) NOT NULL DEFAULT 'RAZORPAY',
    provider_order_id VARCHAR(100) NULL,
    provider_payment_id VARCHAR(100) NULL,
    status VARCHAR(32) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    idempotency_key VARCHAR(100) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_payment_attempts_order
        FOREIGN KEY (order_id) REFERENCES orders (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT uk_payment_attempts_provider_order
        UNIQUE (provider, provider_order_id),
    CONSTRAINT uk_payment_attempts_provider_payment
        UNIQUE (provider, provider_payment_id),
    CONSTRAINT uk_payment_attempts_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT chk_payment_attempts_provider CHECK (provider = 'RAZORPAY'),
    CONSTRAINT chk_payment_attempts_status CHECK (
        status IN ('PENDING', 'SUCCESS', 'FAILED', 'CANCELLED', 'RECONCILIATION_REQUIRED')
    ),
    CONSTRAINT chk_payment_attempts_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_attempts_currency CHECK (currency = 'INR'),
    INDEX idx_payment_attempts_order_status (order_id, status)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
