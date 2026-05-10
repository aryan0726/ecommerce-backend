CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT
);

INSERT INTO categories (name, description) VALUES
('Laptop', 'Portable computers'),
('Mobile', 'Smartphones and accessories'),
('Tablet', 'Tablets and e-readers')
ON CONFLICT (name) DO NOTHING;
