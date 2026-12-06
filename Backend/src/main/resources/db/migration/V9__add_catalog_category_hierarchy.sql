ALTER TABLE categories
    ADD COLUMN parent_id BIGINT NULL AFTER id,
    ADD COLUMN display_order INT NOT NULL DEFAULT 0 AFTER active,
    ADD CONSTRAINT fk_categories_parent
        FOREIGN KEY (parent_id) REFERENCES categories (id)
        ON DELETE RESTRICT ON UPDATE RESTRICT,
    ADD INDEX idx_categories_parent_active_order (parent_id, active, display_order, name);

INSERT INTO categories (name, description, active, display_order) VALUES
    ('Men''s Fashion', 'Clothing, traditional wear and accessories for men.', TRUE, 1),
    ('Women''s Fashion', 'Clothing, traditional wear and accessories for women.', TRUE, 2),
    ('Footwear', 'Everyday footwear arranged by fit and audience.', TRUE, 3),
    ('Electronics', 'Devices, audio, computing and useful accessories.', TRUE, 4),
    ('Sports & Outdoors', 'Sports, fitness and outdoor essentials.', TRUE, 5),
    ('Kitchen', 'Cookware, appliances and kitchen essentials.', TRUE, 6),
    ('Home & Living', 'Furniture, decor, lighting and home essentials.', TRUE, 7),
    ('Beauty & Personal Care', 'Beauty, grooming and personal care.', TRUE, 8),
    ('Books & Stationery', 'Books, writing and desk essentials.', TRUE, 9),
    ('Toys & Games', 'Play, learning and family games.', TRUE, 10),
    ('Grocery & Essentials', 'Everyday pantry and household essentials.', TRUE, 11);

INSERT INTO categories (parent_id, name, description, active, display_order)
SELECT parent.id, child.name, child.description, TRUE, child.display_order
FROM (
    SELECT 'Men''s Fashion' AS parent_name, 'Men''s Clothing' AS name, 'Everyday clothing for men.' AS description, 1 AS display_order UNION ALL
    SELECT 'Men''s Fashion', 'Men''s Traditional Wear', 'Traditional and occasion wear for men.', 2 UNION ALL
    SELECT 'Men''s Fashion', 'Men''s Accessories', 'Bags, belts and accessories for men.', 3 UNION ALL
    SELECT 'Women''s Fashion', 'Women''s Clothing', 'Everyday clothing for women.', 1 UNION ALL
    SELECT 'Women''s Fashion', 'Women''s Traditional Wear', 'Traditional and occasion wear for women.', 2 UNION ALL
    SELECT 'Women''s Fashion', 'Women''s Accessories', 'Bags, jewelry and accessories for women.', 3 UNION ALL
    SELECT 'Footwear', 'Men''s Footwear', 'Footwear styles for men.', 1 UNION ALL
    SELECT 'Footwear', 'Women''s Footwear', 'Footwear styles for women.', 2 UNION ALL
    SELECT 'Footwear', 'Kids'' Footwear', 'Comfortable footwear for children.', 3 UNION ALL
    SELECT 'Electronics', 'Phones & Tablets', 'Mobile phones and tablets.', 1 UNION ALL
    SELECT 'Electronics', 'Computers & Accessories', 'Computers and their accessories.', 2 UNION ALL
    SELECT 'Electronics', 'Audio & Headphones', 'Headphones, speakers and audio gear.', 3 UNION ALL
    SELECT 'Electronics', 'Cameras & Photography', 'Cameras and photography essentials.', 4 UNION ALL
    SELECT 'Sports & Outdoors', 'Fitness & Training', 'Fitness and training essentials.', 1 UNION ALL
    SELECT 'Sports & Outdoors', 'Outdoor Recreation', 'Gear for outdoor activities.', 2 UNION ALL
    SELECT 'Sports & Outdoors', 'Team Sports', 'Equipment for team sports.', 3 UNION ALL
    SELECT 'Kitchen', 'Cookware & Bakeware', 'Pots, pans and baking essentials.', 1 UNION ALL
    SELECT 'Kitchen', 'Small Kitchen Appliances', 'Helpful everyday kitchen appliances.', 2 UNION ALL
    SELECT 'Kitchen', 'Dining & Storage', 'Tableware and food storage.', 3 UNION ALL
    SELECT 'Home & Living', 'Furniture', 'Furniture for everyday living.', 1 UNION ALL
    SELECT 'Home & Living', 'Home Decor', 'Decorative accents for the home.', 2 UNION ALL
    SELECT 'Home & Living', 'Lighting & Bedding', 'Lighting, bedding and soft furnishings.', 3 UNION ALL
    SELECT 'Beauty & Personal Care', 'Skincare', 'Daily skincare essentials.', 1 UNION ALL
    SELECT 'Beauty & Personal Care', 'Haircare', 'Haircare and styling essentials.', 2 UNION ALL
    SELECT 'Beauty & Personal Care', 'Grooming', 'Personal grooming products.', 3 UNION ALL
    SELECT 'Books & Stationery', 'Books', 'Fiction, learning and reference books.', 1 UNION ALL
    SELECT 'Books & Stationery', 'Notebooks & Writing', 'Notebooks, pens and writing supplies.', 2 UNION ALL
    SELECT 'Books & Stationery', 'Office & Study', 'Desk and study essentials.', 3 UNION ALL
    SELECT 'Toys & Games', 'Educational Toys', 'Playful ways to learn.', 1 UNION ALL
    SELECT 'Toys & Games', 'Board Games & Puzzles', 'Games and puzzles for all ages.', 2 UNION ALL
    SELECT 'Toys & Games', 'Outdoor Toys', 'Outdoor play essentials.', 3 UNION ALL
    SELECT 'Grocery & Essentials', 'Pantry', 'Everyday pantry staples.', 1 UNION ALL
    SELECT 'Grocery & Essentials', 'Household Supplies', 'Useful household essentials.', 2
) AS child
JOIN categories parent ON parent.name = child.parent_name;
