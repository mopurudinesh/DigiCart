-- One-time development catalog preview data for the focused Footwear & Watches store.
-- Safe to rerun: existing preview product names and their images are skipped.
-- All listed descriptions, prices and stock counts are placeholders, not real offers.

START TRANSACTION;

INSERT INTO products (category_id, name, description, price, stock, active)
SELECT c.id, demo.name, demo.description, demo.price, demo.stock, TRUE
FROM (
    SELECT 'Sneakers' AS category_name, 'Preview Men''s Pace Runner Sneakers' AS name, 'Demo listing. Description, price and inventory are placeholders.' AS description, 2499.00 AS price, 11 AS stock UNION ALL
    SELECT 'Boots', 'Preview Men''s Trail Boots', 'Demo listing. Description, price and inventory are placeholders.', 3299.00, 8 UNION ALL
    SELECT 'Loafers', 'Preview Men''s Suede Loafers', 'Demo listing. Description, price and inventory are placeholders.', 2199.00, 13 UNION ALL
    SELECT 'Formal Shoes', 'Preview Men''s Oxford Formal Shoes', 'Demo listing. Description, price and inventory are placeholders.', 2899.00, 7 UNION ALL
    SELECT 'Sandals', 'Preview Men''s Everyday Sandals', 'Demo listing. Description, price and inventory are placeholders.', 1199.00, 18 UNION ALL
    SELECT 'Ethnic Footwear', 'Preview Men''s Leather Juttis', 'Demo listing. Description, price and inventory are placeholders.', 1599.00, 9 UNION ALL
    SELECT 'Clogs & Slides', 'Preview Men''s Comfort Clogs', 'Demo listing. Description, price and inventory are placeholders.', 999.00, 16 UNION ALL
    SELECT 'Premium Studio', 'Preview Men''s Chronograph Watch', 'Demo listing. Description, price and inventory are placeholders.', 6999.00, 5 UNION ALL
    SELECT 'Smartwatches', 'Preview Men''s Active Smartwatch', 'Demo listing. Description, price and inventory are placeholders.', 3999.00, 12 UNION ALL
    SELECT 'Classics', 'Preview Men''s Heritage Classic Watch', 'Demo listing. Description, price and inventory are placeholders.', 4999.00, 8 UNION ALL
    SELECT 'Value Picks', 'Preview Men''s Everyday Watch', 'Demo listing. Description, price and inventory are placeholders.', 1799.00, 20 UNION ALL
    SELECT 'Exclusives', 'Preview Men''s Atelier Watch', 'Demo listing. Description, price and inventory are placeholders.', 8999.00, 4 UNION ALL
    SELECT 'New Launches', 'Preview Men''s Launch Edition Watch', 'Demo listing. Description, price and inventory are placeholders.', 5999.00, 6
) AS demo
JOIN categories c ON c.name = demo.category_name AND c.active = TRUE
JOIN categories parent ON parent.id = c.parent_id AND parent.active = TRUE
WHERE NOT EXISTS (SELECT 1 FROM products existing WHERE existing.name = demo.name);

INSERT INTO product_images (product_id, image_url, display_order, alt_text)
SELECT p.id, demo.image_url, 0, demo.alt_text
FROM (
    SELECT 'Preview Men''s Pace Runner Sneakers' AS name, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=85' AS image_url, 'Men''s red running sneaker' AS alt_text UNION ALL
    SELECT 'Preview Men''s Trail Boots', 'https://images.unsplash.com/photo-1608256246200-53e635b5b65f?auto=format&fit=crop&w=900&q=85', 'Men''s leather boots' UNION ALL
    SELECT 'Preview Men''s Suede Loafers', 'https://images.unsplash.com/photo-1531310197839-ccf54634509e?auto=format&fit=crop&w=900&q=85', 'Men''s loafers' UNION ALL
    SELECT 'Preview Men''s Oxford Formal Shoes', 'https://images.unsplash.com/photo-1614252235316-8c857d38b5f4?auto=format&fit=crop&w=900&q=85', 'Men''s formal shoes' UNION ALL
    SELECT 'Preview Men''s Everyday Sandals', 'https://images.unsplash.com/photo-1603487742131-4160ec999306?auto=format&fit=crop&w=900&q=85', 'Men''s sandals' UNION ALL
    SELECT 'Preview Men''s Leather Juttis', 'https://images.unsplash.com/photo-1608256246200-53e635b5b65f?auto=format&fit=crop&w=900&q=85', 'Men''s ethnic footwear' UNION ALL
    SELECT 'Preview Men''s Comfort Clogs', 'https://images.unsplash.com/photo-1543163521-1bf539c55dd2?auto=format&fit=crop&w=900&q=85', 'Men''s clogs and slides' UNION ALL
    SELECT 'Preview Men''s Chronograph Watch', 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=85', 'Men''s chronograph watch' UNION ALL
    SELECT 'Preview Men''s Active Smartwatch', 'https://images.unsplash.com/photo-1524805444758-089113d48a6d?auto=format&fit=crop&w=900&q=85', 'Men''s smartwatch' UNION ALL
    SELECT 'Preview Men''s Heritage Classic Watch', 'https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=900&q=85', 'Classic analog watch' UNION ALL
    SELECT 'Preview Men''s Everyday Watch', 'https://images.unsplash.com/photo-1523170335258-f5ed11844a49?auto=format&fit=crop&w=900&q=85', 'Everyday wristwatch' UNION ALL
    SELECT 'Preview Men''s Atelier Watch', 'https://images.unsplash.com/photo-1524805444758-089113d48a6d?auto=format&fit=crop&w=900&q=85', 'Premium wristwatch' UNION ALL
    SELECT 'Preview Men''s Launch Edition Watch', 'https://images.unsplash.com/photo-1523170335258-f5ed11844a49?auto=format&fit=crop&w=900&q=85', 'New watch collection'
) AS demo
JOIN products p ON p.name = demo.name
WHERE NOT EXISTS (SELECT 1 FROM product_images existing WHERE existing.product_id = p.id);

COMMIT;
