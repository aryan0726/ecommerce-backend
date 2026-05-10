INSERT INTO products (name, description, price, stock_quantity, category_id) VALUES
('Gaming Laptop GTX', 'High-performance gaming laptop', 55000.00, 10, (SELECT id FROM categories WHERE name='Laptop')),
('Business Laptop Pro', 'Lightweight business laptop', 45000.00, 15, (SELECT id FROM categories WHERE name='Laptop')),
('Gaming Phone X', 'Mobile with gaming features', 25000.00, 20, (SELECT id FROM categories WHERE name='Mobile'));
