ALTER TABLE orders
    ADD COLUMN fulfillment_status VARCHAR(24) NOT NULL DEFAULT 'UNFULFILLED';

CREATE TABLE admin_order_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    actor_user_id BIGINT NOT NULL,
    from_status VARCHAR(24) NOT NULL,
    to_status VARCHAR(24) NOT NULL,
    note VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_admin_order_events_order (order_id, created_at),
    CONSTRAINT fk_admin_order_event_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_admin_order_event_actor FOREIGN KEY (actor_user_id) REFERENCES users(id),
    CONSTRAINT chk_admin_order_event_status CHECK (to_status IN ('UNFULFILLED','PROCESSING','SHIPPED','DELIVERED'))
);

CREATE INDEX idx_orders_fulfillment_status ON orders (fulfillment_status, created_at);
