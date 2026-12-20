-- ============================================================================
-- Farmer to Consumer Marketplace - Seed Data SQL
-- Run this in MySQL on database: farm_marketplace
-- (Start the Spring Boot app once first so Hibernate creates all tables.)
-- ============================================================================

USE farm_marketplace;

-- 1. Categories
INSERT INTO categories (id, name, description, active) VALUES
(1, 'Vegetables', 'Fresh farm vegetables harvested daily', TRUE),
(2, 'Fruits', 'Seasonal organic fruits directly from orchards', TRUE),
(3, 'Dairy', 'Pure farm-fresh milk, curd, and dairy products', TRUE),
(4, 'Grains', 'Whole grains, pulses, and cereals', TRUE)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 2. Products
INSERT INTO products (
    id, name, description, price, unit, available_quantity, minimum_order_quantity,
    location, status, category_id, created_at, updated_at
) VALUES
(1, 'Tomato', 'Fresh farm-grown red tomatoes.', 30.00, 'KG', 100.00, 1.00,
 'Patil Farms, Kharghar', 'AVAILABLE', 1, NOW(), NOW()),
(2, 'Onion', 'Crisp red onions harvested locally.', 25.00, 'KG', 80.00, 1.00,
 'Green Field, Nashik', 'AVAILABLE', 1, NOW(), NOW()),
(3, 'Cow Milk', 'Pure farm-fresh A2 cow milk.', 60.00, 'LITRE', 50.00, 1.00,
 'Shinde Dairy, Pune', 'AVAILABLE', 3, NOW(), NOW()),
(4, 'Potato', 'Organic farm potatoes.', 20.00, 'KG', 120.00, 1.00,
 'Sai Farms, Satara', 'AVAILABLE', 1, NOW(), NOW()),
(5, 'Alphonso Mango', 'Sweet Ratnagiri Alphonso mangoes.', 450.00, 'DOZEN', 30.00, 1.00,
 'Konkan Orchards, Ratnagiri', 'AVAILABLE', 2, NOW(), NOW()),
(6, 'Basmati Rice', 'Aged aromatic basmati rice.', 95.00, 'KG', 200.00, 1.00,
 'Deshmukh Grains, Kolhapur', 'AVAILABLE', 4, NOW(), NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name), available_quantity = VALUES(available_quantity);

-- 3. Product Images
INSERT INTO product_images (id, image_url, primary_image, product_id) VALUES
(1, '/images/products/placeholder.svg', TRUE, 1),
(2, '/images/products/placeholder.svg', TRUE, 2),
(3, '/images/products/placeholder.svg', TRUE, 3),
(4, '/images/products/placeholder.svg', TRUE, 4),
(5, '/images/products/placeholder.svg', TRUE, 5),
(6, '/images/products/placeholder.svg', TRUE, 6)
ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);

-- ============================================================================
-- Note on Users:
-- Register Consumer and Farmer accounts via http://localhost:8080/register
-- (or POST /auth/register) so passwords are properly BCrypt-encoded.
-- ============================================================================
