ALTER TABLE products
    ADD COLUMN video_url VARCHAR(2048) NULL AFTER attribute_values;

ALTER TABLE product_reviews
    ADD COLUMN media_urls TEXT NULL AFTER review_text;
