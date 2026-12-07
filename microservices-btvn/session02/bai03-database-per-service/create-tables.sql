\c user_db

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE,
    full_name VARCHAR(255),
    email VARCHAR(255) UNIQUE
);

INSERT INTO users (username, full_name, email) VALUES
    ('minhbt', 'Bui Tien Minh', 'minh@example.com'),
    ('anhnv', 'Nguyen Van Anh', 'anh@example.com');

\c inventory_db

CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    sku VARCHAR(255) UNIQUE,
    quantity INTEGER
);

INSERT INTO products (name, sku, quantity) VALUES
    ('iPhone 15', 'IP15-128', 20),
    ('Samsung S24', 'SS24-256', 15);
