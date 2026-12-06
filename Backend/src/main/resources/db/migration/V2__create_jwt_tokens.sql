CREATE TABLE jwt_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL,
    jwt_id VARCHAR(100) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_jwt_tokens_token_hash UNIQUE (token_hash),
    CONSTRAINT uk_jwt_tokens_jwt_id UNIQUE (jwt_id),
    CONSTRAINT fk_jwt_tokens_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_jwt_tokens_expiry CHECK (expires_at > created_at),
    INDEX idx_jwt_tokens_user_id (user_id),
    INDEX idx_jwt_tokens_expires_at (expires_at)
) ENGINE=InnoDB
  DEFAULT CHARACTER SET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;
