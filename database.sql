CREATE DATABASE IF NOT EXISTS coffee_shop_pos;
USE coffee_shop_pos;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CASHIER') NOT NULL,
    enabled BIT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(10, 2) NOT NULL,
    stock_quantity INT NOT NULL,
    image_url VARCHAR(255),
    active BIT NOT NULL DEFAULT 1,
    category_id BIGINT NOT NULL,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(255) NOT NULL UNIQUE,
    order_date DATETIME(6) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    tax DECIMAL(10, 2) NOT NULL,
    discount DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    payment_method ENUM('CASH', 'CARD', 'MOBILE') NOT NULL,
    cashier_name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS order_details (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    line_total DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_details_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_details_product FOREIGN KEY (product_id) REFERENCES products(id)
);

INSERT IGNORE INTO categories (id, name, description) VALUES
(1, 'Coffee', 'Espresso, latte, cappuccino and brewed coffee'),
(2, 'Tea', 'Hot and iced teas'),
(3, 'Pastry', 'Fresh bakery items');

INSERT IGNORE INTO products (id, name, description, price, stock_quantity, image_url, active, category_id) VALUES
(1, 'Espresso', 'Rich single shot espresso', 2.50, 100, '/uploads/default-coffee.svg', 1, 1),
(2, 'Cappuccino', 'Espresso with steamed milk foam', 4.25, 100, '/uploads/default-coffee.svg', 1, 1),
(3, 'Iced Latte', 'Chilled espresso with milk', 4.75, 100, '/uploads/default-coffee.svg', 1, 1),
(4, 'Matcha Latte', 'Ceremonial matcha with milk', 4.95, 100, '/uploads/default-coffee.svg', 1, 2),
(5, 'Croissant', 'Butter croissant', 3.25, 100, '/uploads/default-coffee.svg', 1, 3);

-- Demo passwords are admin123 and cashier123.
INSERT IGNORE INTO users (id, full_name, username, password, role, enabled) VALUES
(1, 'Administrator', 'admin', '{noop}admin123', 'ADMIN', 1),
(2, 'Cashier', 'cashier', '{noop}cashier123', 'CASHIER', 1);

UPDATE products
SET image_url = '/uploads/default-coffee.svg'
WHERE image_url IS NULL OR image_url = '';
