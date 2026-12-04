-- Category hierarchy seeded on first migration. Subselects keep this idempotent
-- and independent of identity column values.

INSERT INTO categories (name, parent_id, description)
SELECT 'All Items', NULL, 'Root category'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'All Items');

INSERT INTO categories (name, parent_id, description)
SELECT 'Electronics', (SELECT category_id FROM categories WHERE name = 'All Items'),
       'Phones, laptops, chargers and gadgets'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Electronics');

INSERT INTO categories (name, parent_id, description)
SELECT 'Mobile', (SELECT category_id FROM categories WHERE name = 'Electronics'),
       'Smartphones and feature phones'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Mobile');

INSERT INTO categories (name, parent_id, description)
SELECT 'Laptop', (SELECT category_id FROM categories WHERE name = 'Electronics'),
       'Laptops, tablets and accessories'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Laptop');

INSERT INTO categories (name, parent_id, description)
SELECT 'Accessories', (SELECT category_id FROM categories WHERE name = 'All Items'),
       'Wallets, watches, bags and keys'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Accessories');

INSERT INTO categories (name, parent_id, description)
SELECT 'Wallet', (SELECT category_id FROM categories WHERE name = 'Accessories'),
       'Wallets and purses'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Wallet');

INSERT INTO categories (name, parent_id, description)
SELECT 'Watch', (SELECT category_id FROM categories WHERE name = 'Accessories'),
       'Wrist watches and smart watches'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Watch');

INSERT INTO categories (name, parent_id, description)
SELECT 'Keys', (SELECT category_id FROM categories WHERE name = 'Accessories'),
       'Room, vehicle and locker keys'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Keys');

INSERT INTO categories (name, parent_id, description)
SELECT 'Stationery', (SELECT category_id FROM categories WHERE name = 'All Items'),
       'Books, notes and writing material'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Stationery');

INSERT INTO categories (name, parent_id, description)
SELECT 'Books', (SELECT category_id FROM categories WHERE name = 'Stationery'),
       'Textbooks and notebooks'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Books');

INSERT INTO categories (name, parent_id, description)
SELECT 'Water Bottles', (SELECT category_id FROM categories WHERE name = 'All Items'),
       'Reusable bottles and flasks'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Water Bottles');

INSERT INTO categories (name, parent_id, description)
SELECT 'ID Cards', (SELECT category_id FROM categories WHERE name = 'All Items'),
       'College identity cards and badges'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'ID Cards');
