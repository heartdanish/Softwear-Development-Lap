-- Create the database
CREATE DATABASE IF NOT EXISTS cart_db;
USE cart_db;

-- Create cart_items table
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    sku VARCHAR(50) NOT NULL,
    image_url VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert sample data
INSERT INTO cart_items (name, sku, image_url, price, quantity) VALUES
('Wireless Headphones', 'SKU-1001', 'https://picsum.photos/80?1', 89.99, 1),
('Mechanical Keyboard', 'SKU-1002', 'https://picsum.photos/80?2', 129.50, 2),
('Ergonomic Mouse', 'SKU-1003', 'https://picsum.photos/80?3', 49.95, 1);
