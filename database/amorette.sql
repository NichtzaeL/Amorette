CREATE DATABASE IF NOT EXISTS amorette;
USE amorette;

-- =========================================
-- TABLE: menu_items
-- =========================================
CREATE TABLE IF NOT EXISTS menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category ENUM('Drink', 'Food') NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,

    CHECK (price >= 0)
);

-- =========================================
-- TABLE: orders
-- =========================================
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    status ENUM(
        'Pending',
        'Preparing',
        'Completed'
    ) DEFAULT 'Pending',

    CHECK (total >= 0)
);

-- =========================================
-- TABLE: order_details
-- =========================================
CREATE TABLE IF NOT EXISTS order_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_menu
        FOREIGN KEY (menu_id)
        REFERENCES menu_items(id),

    CHECK (quantity > 0),
    CHECK (unit_price >= 0),
    CHECK (subtotal >= 0)
);

-- =========================================
-- SAMPLE DATA: MENU
-- =========================================
INSERT INTO menu_items
(name, category, price, is_available)
VALUES
('Matcha Latte', 'Drink', 25000, TRUE),
('Strawberry Milk', 'Drink', 22000, TRUE),
('Iced Americano', 'Drink', 18000, TRUE),
('Chocolate Croissant', 'Food', 20000, TRUE),
('Strawberry Cake', 'Food', 28000, TRUE),
('Chicken Sandwich', 'Food', 30000, TRUE);

-- =========================================
-- CHECK TABLES AND DATA
-- =========================================
SELECT * FROM menu_items;
SELECT * FROM orders;
SELECT * FROM order_details;