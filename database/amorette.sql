CREATE DATABASE IF NOT EXISTS amorette;
USE amorette;

CREATE TABLE IF NOT EXISTS menu (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100)  NOT NULL,
    category     ENUM('Food', 'Drink') NOT NULL,
    price        DECIMAL(10,2) NOT NULL CHECK (price > 0),
    detail       VARCHAR(50)   NOT NULL DEFAULT '',
    is_available TINYINT(1)    NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS orders (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    order_date DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      DECIMAL(12,2) NOT NULL DEFAULT 0,
    status     VARCHAR(20)   NOT NULL DEFAULT 'Menunggu'
);

CREATE TABLE IF NOT EXISTS order_detail (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    order_id   INT           NOT NULL,
    menu_id    INT           NOT NULL,
    quantity   INT           NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_id)  REFERENCES menu(id)
);

INSERT INTO menu (name, category, price, detail, is_available) VALUES
('Croissant Butter',  'Food',  22000, 'Regular', 1),
('Spaghetti Carbonara','Food', 35000, 'Large',   1),
('Nasi Goreng Amorette','Food',28000, 'Regular', 1),
('Iced Latte',        'Drink', 25000, 'Medium',  1),
('Matcha Latte',      'Drink', 28000, 'Large',   1),
('Lemon Tea',         'Drink', 15000, 'Small',   0);