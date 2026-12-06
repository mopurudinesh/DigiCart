CREATE TABLE store_settings (
    id TINYINT NOT NULL,
    display_name VARCHAR(80) NOT NULL,
    support_email VARCHAR(254) NOT NULL,
    low_stock_threshold INT NOT NULL DEFAULT 5,
    updated_by BIGINT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_store_settings_actor FOREIGN KEY (updated_by) REFERENCES users(id),
    CONSTRAINT chk_store_settings_singleton CHECK (id = 1),
    CONSTRAINT chk_store_settings_stock CHECK (low_stock_threshold BETWEEN 1 AND 1000)
);

INSERT INTO store_settings (id,display_name,support_email,low_stock_threshold)
VALUES (1,'DigiCart','digicart.helpdesk@gmail.com',5);
