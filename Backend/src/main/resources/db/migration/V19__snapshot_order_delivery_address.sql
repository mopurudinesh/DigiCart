ALTER TABLE orders
    ADD COLUMN delivery_address_id BIGINT NULL AFTER expires_at,
    ADD COLUMN delivery_label VARCHAR(40) NULL AFTER expires_at,
    ADD COLUMN delivery_recipient_name VARCHAR(120) NULL AFTER delivery_label,
    ADD COLUMN delivery_phone_number VARCHAR(20) NULL AFTER delivery_recipient_name,
    ADD COLUMN delivery_address_line1 VARCHAR(180) NULL AFTER delivery_phone_number,
    ADD COLUMN delivery_address_line2 VARCHAR(180) NULL AFTER delivery_address_line1,
    ADD COLUMN delivery_city VARCHAR(100) NULL AFTER delivery_address_line2,
    ADD COLUMN delivery_state VARCHAR(100) NULL AFTER delivery_city,
    ADD COLUMN delivery_postal_code VARCHAR(20) NULL AFTER delivery_state,
    ADD COLUMN delivery_country VARCHAR(80) NULL AFTER delivery_postal_code;
