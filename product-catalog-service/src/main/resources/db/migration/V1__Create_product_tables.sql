-- Create categories table
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    parent_id BIGINT REFERENCES categories(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Create products table
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    sku VARCHAR(100) UNIQUE NOT NULL,
    category_id BIGINT REFERENCES categories(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    image_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_categories_parent_id ON categories(parent_id);
CREATE INDEX idx_categories_active ON categories(active);
CREATE INDEX idx_products_category_id ON products(category_id);
CREATE INDEX idx_products_sku ON products(sku);
CREATE INDEX idx_products_active ON products(active);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_price ON products(price);

-- Insert sample categories
INSERT INTO categories (name, description, active) VALUES
('Electronics', 'Electronic devices and accessories', true),
('Clothing', 'Apparel and fashion items', true),
('Books', 'Books and publications', true),
('Home & Garden', 'Home improvement and garden supplies', true);

-- Insert sample products
INSERT INTO products (name, description, price, sku, category_id, active) VALUES
('Wireless Headphones', 'High-quality wireless headphones with noise cancellation', 199.99, 'WH-001', 1, true),
('Smart Watch', 'Fitness tracking smart watch with heart rate monitor', 299.99, 'SW-001', 1, true),
('Cotton T-Shirt', 'Comfortable 100% cotton t-shirt', 29.99, 'TS-001', 2, true),
('Java Programming Book', 'Comprehensive guide to Java programming', 49.99, 'BK-001', 3, true),
('Garden Hose', 'Durable 50ft garden hose', 39.99, 'GH-001', 4, true);