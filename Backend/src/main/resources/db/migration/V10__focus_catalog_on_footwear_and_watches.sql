-- Retain old catalog records for history, but hide the broad placeholder departments.
UPDATE products SET active = FALSE WHERE name LIKE 'Demo %';
UPDATE categories SET active = FALSE;

-- Reuse the existing footwear department and add the second focused department.
UPDATE categories
SET parent_id = NULL, active = TRUE, display_order = 1,
    description = 'Men''s sneakers, boots, loafers, formal shoes, sandals and more.'
WHERE name = 'Footwear';

INSERT INTO categories (name, description, active, display_order)
SELECT 'Watches', 'Everyday watches, smartwatches and classic timepieces.', TRUE, 2
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Watches');

INSERT INTO categories (parent_id, name, description, active, display_order)
SELECT parent.id, child.name, child.description, TRUE, child.display_order
FROM (
    SELECT 'Footwear' AS parent_name, 'Sneakers' AS name, 'Casual and everyday sneakers for men.' AS description, 1 AS display_order UNION ALL
    SELECT 'Footwear', 'Boots', 'Durable boots for everyday wear and outdoor use.', 2 UNION ALL
    SELECT 'Footwear', 'Loafers', 'Slip-on loafers for work and casual outfits.', 3 UNION ALL
    SELECT 'Footwear', 'Formal Shoes', 'Polished shoes for business and special occasions.', 4 UNION ALL
    SELECT 'Footwear', 'Sandals', 'Comfortable open footwear for warm days.', 5 UNION ALL
    SELECT 'Footwear', 'Ethnic Footwear', 'Traditional juttis and occasion footwear for men.', 6 UNION ALL
    SELECT 'Footwear', 'Clogs & Slides', 'Easy slip-on clogs and slides.', 7 UNION ALL
    SELECT 'Watches', 'Premium Studio', 'Statement watches with premium styling.', 1 UNION ALL
    SELECT 'Watches', 'Smartwatches', 'Connected watches for everyday use.', 2 UNION ALL
    SELECT 'Watches', 'Classics', 'Timeless analog watches for daily wear.', 3 UNION ALL
    SELECT 'Watches', 'Value Picks', 'Dependable styles at an approachable price.', 4 UNION ALL
    SELECT 'Watches', 'Exclusives', 'Distinctive watches in limited styles.', 5 UNION ALL
    SELECT 'Watches', 'New Launches', 'Fresh additions to the watch collection.', 6
) AS child
JOIN categories parent ON parent.name = child.parent_name
WHERE NOT EXISTS (SELECT 1 FROM categories existing WHERE existing.name = child.name);

-- Correctly reactivate and order any matching categories retained from an earlier local run.
UPDATE categories category
JOIN (
    SELECT 'Footwear' AS parent_name, 'Sneakers' AS name, 1 AS display_order UNION ALL
    SELECT 'Footwear', 'Boots', 2 UNION ALL
    SELECT 'Footwear', 'Loafers', 3 UNION ALL
    SELECT 'Footwear', 'Formal Shoes', 4 UNION ALL
    SELECT 'Footwear', 'Sandals', 5 UNION ALL
    SELECT 'Footwear', 'Ethnic Footwear', 6 UNION ALL
    SELECT 'Footwear', 'Clogs & Slides', 7 UNION ALL
    SELECT 'Watches', 'Premium Studio', 1 UNION ALL
    SELECT 'Watches', 'Smartwatches', 2 UNION ALL
    SELECT 'Watches', 'Classics', 3 UNION ALL
    SELECT 'Watches', 'Value Picks', 4 UNION ALL
    SELECT 'Watches', 'Exclusives', 5 UNION ALL
    SELECT 'Watches', 'New Launches', 6
) desired ON desired.name = category.name
JOIN categories parent ON parent.name = desired.parent_name
SET category.parent_id = parent.id, category.active = TRUE, category.display_order = desired.display_order;
